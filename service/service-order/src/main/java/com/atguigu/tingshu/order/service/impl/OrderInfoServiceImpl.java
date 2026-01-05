package com.atguigu.tingshu.order.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.IdUtil;
import com.atguigu.tingshu.account.AccountFeignClient;
import com.atguigu.tingshu.album.AlbumFeignClient;
import com.atguigu.tingshu.common.config.redis.RedisConfig;
import com.atguigu.tingshu.common.constant.RedisConstant;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.common.execption.GuiguException;
import com.atguigu.tingshu.common.rabbit.constant.MqConst;
import com.atguigu.tingshu.common.rabbit.service.RabbitService;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.model.album.AlbumInfo;
import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.model.order.OrderDerate;
import com.atguigu.tingshu.model.order.OrderDetail;
import com.atguigu.tingshu.model.order.OrderInfo;
import com.atguigu.tingshu.model.user.VipServiceConfig;
import com.atguigu.tingshu.order.helper.SignHelper;
import com.atguigu.tingshu.order.mapper.OrderDerateMapper;
import com.atguigu.tingshu.order.mapper.OrderDetailMapper;
import com.atguigu.tingshu.order.mapper.OrderInfoMapper;
import com.atguigu.tingshu.order.service.OrderInfoService;
import com.atguigu.tingshu.user.client.UserFeignClient;
import com.atguigu.tingshu.vo.account.AccountDeductVo;
import com.atguigu.tingshu.vo.album.TrackStatVo;
import com.atguigu.tingshu.vo.order.OrderDerateVo;
import com.atguigu.tingshu.vo.order.OrderDetailVo;
import com.atguigu.tingshu.vo.order.OrderInfoVo;
import com.atguigu.tingshu.vo.order.TradeVo;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import com.atguigu.tingshu.vo.user.UserPaidRecordVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@SuppressWarnings({"all"})
@RefreshScope
public class OrderInfoServiceImpl extends ServiceImpl<OrderInfoMapper, OrderInfo> implements OrderInfoService {

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private RedisConfig redisConfig;

    @Autowired
    private AlbumFeignClient albumFeignClient;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private OrderDerateMapper orderDerateMapper;

    @Autowired
    private AccountFeignClient  accountFeignClient;

    @Autowired
    private RabbitService   rabbitService;

    //获取Nacos中配置的订单超时时间
    //注意：热部署更新配置需要在类上使用@RefreshScope注解
    @Value("${order.cancel}")
    private int ttl;
    

    /**
     * 订单确认(数据汇总)
     * @param tradeVo
     * @param userId
     * @return
     */
    @Override
    public OrderInfoVo trade(TradeVo tradeVo, Long userId) {
        OrderInfoVo orderInfoVo = new OrderInfoVo();
        //1, 初始化数
        // 订单总金额
        BigDecimal orderAmount = new BigDecimal(0.00);
        //减免总金额
        BigDecimal derateAmount = new BigDecimal(0.00);
        //订单原始金额
        BigDecimal originalAmount = new BigDecimal(0.00);

        List<OrderDetailVo> orderDetailVoList = new ArrayList<>();
        List<OrderDerateVo> orderDerateVoList = new ArrayList<>();

        String itemType = tradeVo.getItemType();
        //判断当前商品类型
        if (SystemConstant.ORDER_ITEM_TYPE_VIP.equals(itemType)){ //VIP会员
            VipServiceConfig vipServiceConfig = userFeignClient.getVipServiceConfig(tradeVo.getItemId()).getData();
            Assert.notNull(vipServiceConfig,"选择套餐,{}有误",tradeVo.getItemId());

            //封装数据
            //订单原始金额
            originalAmount = vipServiceConfig.getPrice();
            //订单减免总金额
            //对比折后价和原价是否相同，若不相同则设置减免总金额
            if (vipServiceConfig.getPrice().compareTo(vipServiceConfig.getDiscountPrice()) != 0){
                derateAmount = vipServiceConfig.getPrice().subtract(vipServiceConfig.getDiscountPrice());
            }

            //订单总金额
            orderAmount = vipServiceConfig.getDiscountPrice();

            //封装订单明细数据
            OrderDetailVo orderDetailVo = new OrderDetailVo();
            orderDetailVo.setItemId(tradeVo.getItemId());
            orderDetailVo.setItemName( "会员:" + vipServiceConfig.getName());
            orderDetailVo.setItemPrice(vipServiceConfig.getPrice());
            orderDetailVo.setItemUrl(vipServiceConfig.getImageUrl());
            orderDetailVoList.add(orderDetailVo);

            //封装订单减免明细数据
            if (vipServiceConfig.getPrice().compareTo(vipServiceConfig.getDiscountPrice()) != 0){
                OrderDerateVo orderDerateVo = new OrderDerateVo();
                orderDerateVo.setDerateType(SystemConstant.ORDER_DERATE_VIP_SERVICE_DISCOUNT);
                orderDerateVo.setDerateAmount(vipServiceConfig.getPrice().subtract(vipServiceConfig.getDiscountPrice()));
                orderDerateVo.setRemarks("会员限时优惠:" + derateAmount);
                orderDerateVoList.add(orderDerateVo);
            }

        } else if (SystemConstant.ORDER_ITEM_TYPE_ALBUM.equals(itemType)) {
            // 专辑交易单
            Long albumId = tradeVo.getItemId();
            //远程调用用户微服务，检查当前用户是否已经购买了该商品，若已购买该专辑，直接抛异常
            Boolean isPaid = userFeignClient.isPaidAlbum(albumId).getData();
            if (isPaid){
                throw new RuntimeException("用户已经购买了该专辑,"+ albumId);
            }

            //远程调用获取专辑详情信息，
            AlbumInfo albumInfo = albumFeignClient.getAlbumInfo(albumId).getData();
            Assert.notNull(albumInfo,"当前要查询的id为:{}的专辑详情不存在",albumId);

            //远程调用用户微服务，检查当前用户的VIP是否过期
            UserInfoVo userInfoVo = userFeignClient.getUserInfoVo(userId).getData();
            Assert.notNull(userInfoVo,"当前用户不存在:", userId);

            //判断当前VIP是否过期
            Boolean isVIP = false;
            if (userInfoVo.getIsVip().intValue() == 1 && userInfoVo.getVipExpireTime().after(new Date())){
                isVIP = true;
            }

            //当前专辑的原价
            originalAmount = albumInfo.getPrice();

            //折扣策略
            //若不为VIP且专辑有普通折扣，按普通折扣价格计算
            if (!isVIP && albumInfo.getDiscount().intValue() != -1){
               orderAmount = albumInfo.getPrice().multiply(albumInfo.getDiscount());
            }
            //若为VIP且专辑有VIP专属的折扣，按照 VIP进行折扣
            if (isVIP && albumInfo.getVipDiscount().intValue() != -1){
                orderAmount = albumInfo.getPrice().multiply(albumInfo.getVipDiscount());
            }

            //计算差价
            if (orderAmount.compareTo(originalAmount) != 0){
                derateAmount = originalAmount.subtract(orderAmount);
            }

            //封装订单明细数据
            OrderDetailVo orderDetailVo = new OrderDetailVo();
            orderDetailVo.setItemId(albumId);
            orderDetailVo.setItemName(albumInfo.getAlbumTitle());
            orderDetailVo.setItemPrice(originalAmount);
            orderDetailVo.setItemUrl(albumInfo.getCoverUrl());
            orderDetailVoList.add(orderDetailVo);

            if (orderAmount.compareTo(originalAmount) != 0){
                OrderDerateVo orderDerateVo = new OrderDerateVo();
                orderDerateVo.setRemarks("专辑限时优惠" + derateAmount);
                orderDerateVo.setDerateType(SystemConstant.ORDER_DERATE_ALBUM_DISCOUNT);
                orderDerateVo.setDerateAmount(derateAmount);
                orderDerateVoList.add(orderDerateVo);
            }

        } else if (SystemConstant.ORDER_ITEM_TYPE_TRACK.equals(itemType)) {
            // 声音交易单
            Long trackId = tradeVo.getItemId();
            Integer trackCount = tradeVo.getTrackCount();
            //远程调用专辑服务获取当前要购买的音频列表
            List<TrackInfo> waitBuyTrackList = albumFeignClient.findPaidTrackInfoList(trackId, trackCount).getData();
            Assert.notNull(waitBuyTrackList,"不存在待结算的声音,{},{}",trackId,trackCount);

            //远程调用专辑服务获取当前单个音频的价格
            Long albumId = waitBuyTrackList.get(0).getAlbumId();
            AlbumInfo albumInfo = albumFeignClient.getAlbumInfo(albumId).getData();
            Assert.notNull(albumInfo,"专辑{}信息为空",albumId);
            BigDecimal price = albumInfo.getPrice();

            orderDetailVoList = waitBuyTrackList.stream()
                    .map(trackInfo -> {
                        OrderDetailVo orderDetailVo = new OrderDetailVo();
                        orderDetailVo.setItemId(trackInfo.getId());
                        orderDetailVo.setItemName(trackInfo.getTrackTitle());
                        orderDetailVo.setItemPrice(price);
                        orderDetailVo.setItemUrl(trackInfo.getCoverUrl());
                        return orderDetailVo;
                    })
                    .collect(Collectors.toList());
        }

        orderInfoVo.setOrderAmount(orderAmount);
        orderInfoVo.setDerateAmount(derateAmount);
        orderInfoVo.setOriginalAmount(originalAmount);
        orderInfoVo.setOrderDetailVoList(orderDetailVoList);
        orderInfoVo.setOrderDerateVoList(orderDerateVoList);
        //付款项目类型
        orderInfoVo.setItemType(itemType);

        //给这个交易流水生成唯一订单编号存入redis
        String tradeNo = IdUtil.randomUUID();
        String tradeKey = RedisConstant.ORDER_TRADE_NO_PREFIX + userId;
        redisTemplate.opsForValue().set(tradeKey, tradeNo,RedisConstant.ORDER_TRADE_EXPIRE, TimeUnit.MINUTES);
        orderInfoVo.setTradeNo(tradeNo);


        //时间戳
        orderInfoVo.setTimestamp(System.currentTimeMillis());

        //签名
        //将订单vo转换为map
        Map<String, Object> orderInfoVoMap = BeanUtil.beanToMap(orderInfoVo, false, true);
        String sign = SignHelper.getSign(orderInfoVoMap);
        orderInfoVo.setSign(sign);
        return orderInfoVo;
    }

    /**
     * 提交订单
     * @param userId
     * @param orderInfoVo
     * @return
     */
    @Override
    @GlobalTransactional(rollbackFor = Exception.class)
    public Map<String, String> submitOrder(Long userId, OrderInfoVo orderInfoVo) {
        //1. 校验
        // 1.1 校验订单，防止用户重复提交
        this.checkTradeNo(orderInfoVo, userId);

        //1.2  签名校验，防止数据被篡改
        this.checkSign(orderInfoVo);

        //2. 保存订单
        OrderInfo orderInfo = this.saveOrderInfo(orderInfoVo,userId);

        //3. 支付处理
        //3.1 判断当前的支付方式
        if (SystemConstant.ORDER_PAY_WAY_WEIXIN.equals(orderInfo.getPayWay())){
            //TODO 微信支付
            rabbitService.sendDealyMessage(
                    MqConst.EXCHANGE_CANCEL_ORDER,
                    MqConst.ROUTING_CANCEL_ORDER,
                    orderInfo.getId(),
                    ttl
                    );
        } else if (SystemConstant.ORDER_PAY_WAY_ALIPAY.equals(orderInfo.getPayWay())) {
            //TODO 支付宝支付
        }else if (SystemConstant.ORDER_PAY_ACCOUNT.equals(orderInfo.getPayWay())) {
            //账户余额支付
            this.handleAccountPayment(orderInfo,orderInfoVo);
        }

        //4. 返回订单编号
        Map<String,String> map = new HashMap<>();
        map.put("orderNo", orderInfo.getOrderNo());

        return map;
    }

    /**
     * 订单账户余额支付
     * @param orderInfo
     * @param orderInfoVo
     */
    private void handleAccountPayment(OrderInfo orderInfo, OrderInfoVo orderInfoVo) {
        //1. 处理扣减余额
        //1.1 构建扣减余额对象
        AccountDeductVo accountDeductVo = new AccountDeductVo();
        accountDeductVo.setOrderNo(orderInfo.getOrderNo());
        accountDeductVo.setUserId(orderInfo.getUserId());
        accountDeductVo.setAmount(orderInfo.getOrderAmount());
        accountDeductVo.setContent(orderInfo.getOrderTitle());
        Result result = accountFeignClient.checkAndDeduct(accountDeductVo);

        //1.2 校验结果返回状态
        if (!(result.getCode().equals(200))){
            throw new GuiguException(500,"当前用户账户余额不足");
        }

        //2. 更新订单支付成功后的状态
        orderInfo.setOrderStatus(SystemConstant.ORDER_STATUS_PAID);
        orderInfoMapper.updateById(orderInfo);

        //3. 商品发货
        //3.1 构建虚拟商品 vo对象
        UserPaidRecordVo userPaidRecordVo = new UserPaidRecordVo();
        userPaidRecordVo.setOrderNo(orderInfo.getOrderNo());
        userPaidRecordVo.setUserId(orderInfo.getUserId());
        userPaidRecordVo.setItemType(orderInfo.getItemType());

        //3.2 虚拟商品列表
        List<Long> itemIds = orderInfo.getOrderDetailList()
                .stream()
                .map(OrderDetail::getItemId)
                .collect(Collectors.toList());
        userPaidRecordVo.setItemIdList(itemIds);

        result = userFeignClient.savePaidRecord(userPaidRecordVo);

        //3.3 校验虚拟商品发货是否成功
        if (!result.getCode().equals(200)){
            throw new GuiguException(500,"虚拟货品发货失败");
        }


    }

    /**
     * 校验订单号：防止重复提交
     * @param orderInfoVo
     * @param userId
     */
    @Override
    public void checkTradeNo(OrderInfoVo orderInfoVo, Long userId) {
        //1. 构建redis key
        String redisKey = RedisConstant.ORDER_TRADE_NO_PREFIX + userId;

        //2. 创建lua脚本
        String luaScript = "if redis.call('get',KEYS[1]) == ARGV[1] then " +
                "    return redis.call('del',KEYS[1]) " +
                "else " +
                "    return 0 " +
                "end";

        //3. 封装脚本对象
        DefaultRedisScript<Boolean> booleanDefaultRedisScript = new DefaultRedisScript<>(
                luaScript,
                Boolean.class
        );

        //4. 执行lua脚本
        Boolean execute = (Boolean) redisTemplate.execute(
                booleanDefaultRedisScript,
                Arrays.asList(redisKey),
                orderInfoVo.getTradeNo());

        //5. 校验结果
        if (!execute){
            throw new GuiguException(500,"流水号校验失败请重试");
        }


    }

    /**
     * 校验签名：防止数据被篡改
     * @param orderInfoVo
     */
    @Override
    public void checkSign(OrderInfoVo orderInfoVo) {
        //转成map对象
        Map<String, Object> orderInfoVoMap = BeanUtil.beanToMap(orderInfoVo);

        //移除payWay；在订单确认页生成签名时，payWay为空
        orderInfoVoMap.remove("payWay");

        //校验签名
        SignHelper.checkSign(orderInfoVoMap);
    }

    /**
     * 保存订单
     * @param orderInfoVo
     * @param userId
     */
    @Override
    public OrderInfo saveOrderInfo(OrderInfoVo orderInfoVo, Long userId) {
        //1. 保存订单主表
        OrderInfo orderInfo = BeanUtil.copyProperties(orderInfoVo, OrderInfo.class);

        //1.1 订单状态未支付
        orderInfo.setOrderStatus(SystemConstant.ORDER_STATUS_UNPAID);

        //1.2 下单用户
        orderInfo.setUserId(userId);

        //1.3 设置订单标题
        List<OrderDetailVo> orderDetailVoList = orderInfoVo.getOrderDetailVoList();
        if (CollUtil.isNotEmpty(orderDetailVoList)){
            orderInfo.setOrderTitle(orderDetailVoList.get(0).getItemName());
        }

        //1.4 生成唯一订单id
        String orderNo = this.generateOrderNo();
        orderInfo.setOrderNo(orderNo);

        //1.5 保存
        orderInfoMapper.insert(orderInfo);
        Long orderId = orderInfo.getId();

        //2. 保存订单明细
        List<OrderDetail> orderDetailList = new ArrayList<>();
        if (CollUtil.isNotEmpty(orderDetailVoList)){
            orderDetailVoList.stream().forEach(orderDetailVo -> {
                OrderDetail orderDetail = BeanUtil.copyProperties(orderDetailVo, OrderDetail.class);
                orderDetail.setOrderId(orderId);
                orderDetailList.add(orderDetail);
                //2.1 插入订单明细表
                orderDetailMapper.insert(orderDetail);
            });
            orderInfo.setOrderDetailList(orderDetailList);
        }

        //3. 保存订单优惠明细
        List<OrderDerateVo> orderDerateVoList = orderInfoVo.getOrderDerateVoList();
        List<OrderDerate> orderDerateList = new ArrayList<>();
        if (CollUtil.isNotEmpty(orderDerateVoList)){

            orderDerateVoList.stream().forEach(orderDerateVo -> {
                OrderDerate orderDerate = BeanUtil.copyProperties(orderDerateVo, OrderDerate.class);
                orderDerate.setOrderId(orderId);
                orderDerateList.add(orderDerate);
                //3.1 插入订单优惠明细表
                orderDerateMapper.insert(orderDerate);
            });
            orderInfo.setOrderDerateList(orderDerateList);
        }

        return orderInfo;
    }

    /**
     * 根据订单号获取订单相关信息
     * @param orderNo
     * @return
     */
    @Override
    public OrderInfo getOrderInfo(String orderNo) {
        OrderInfo orderInfo = orderInfoMapper.selectOne(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getOrderNo,orderNo));

        if (orderInfo != null){
            //查询订单明细
            List<OrderDetail> orderDetailList = orderDetailMapper.selectList(new LambdaQueryWrapper<OrderDetail>()
                    .eq(OrderDetail::getOrderId, orderInfo.getId()));
            if (CollUtil.isNotEmpty(orderDetailList)){
                orderInfo.setOrderDetailList(orderDetailList);
            }
            //查询订单优惠明细
            List<OrderDerate> orderDerateList = orderDerateMapper.selectList(new LambdaQueryWrapper<OrderDerate>()
                    .eq(OrderDerate::getOrderId, orderInfo.getId()));
            if (CollUtil.isNotEmpty(orderDerateList)){
                orderInfo.setOrderDerateList(orderDerateList);
            }
        }
        return orderInfo;
    }

    /**
     * 查询当前用户订单列表（包含订单商品明细）
     * @param pageInfo
     * @param userId
     * @return
     */
    @Override
    public Page<OrderInfo> findUserPage(Page<OrderInfo> pageInfo, Long userId) {
        pageInfo = orderInfoMapper.findUserPage(pageInfo,userId);
        return pageInfo;
    }

    /**
     * 取消订单
     * @param orderId
     */
    @Override
    @Transactional
    public void cancelOrder(String orderId) {
        OrderInfo orderInfo = orderInfoMapper.selectById(orderId);

        //幂等性处理，防止重复处理
        String lockKey = RedisConstant.ORDER_CANCEL_PREFIX + orderId;
        Boolean ifAbsent = redisTemplate.opsForValue().setIfAbsent(lockKey, "", RedisConstant.ORDER_CANCEL_EXPIRE, TimeUnit.MINUTES);

        if (ifAbsent){
            try {
                //只有未支付的订单才可以取消订单
                if (SystemConstant.ORDER_STATUS_UNPAID.equals(orderInfo.getOrderStatus())){
                    orderInfo.setOrderStatus(SystemConstant.ORDER_STATUS_CANCEL);

                    orderInfoMapper.updateById(orderInfo);
                    log.info("取消订单成功,{}",orderId);
                }else {
                    log.info("当前订单已支付,{}",orderId);
                }
            } finally {
                redisTemplate.delete(lockKey);
            }
        }

    }

    /**
     * 更新订单状态：支付成功
     * @param orderNo
     */
    @Override
    public void orderPaySuccess(String orderNo) {
        //1. 修改订单状态支付成功
        OrderInfo orderInfo = this.getOrderInfo(orderNo);
        orderInfo.setOrderStatus(SystemConstant.ORDER_STATUS_PAID);
        orderInfoMapper.updateById(orderInfo);

        //2. 远程调用用户服务完成虚拟物品发货
        UserPaidRecordVo userPaidRecordVo = new UserPaidRecordVo();
        userPaidRecordVo.setOrderNo(orderNo);
        userPaidRecordVo.setUserId(orderInfo.getUserId());
        userPaidRecordVo.setItemType(orderInfo.getItemType());

        //2.1 虚拟商品id列表
        List<OrderDetail> orderDetailList = orderInfo.getOrderDetailList();
        if (CollUtil.isNotEmpty(orderDetailList)){
            List<Long> itemIds = orderDetailList.stream()
                    .map(OrderDetail::getItemId)
                    .collect(Collectors.toList());
            userPaidRecordVo.setItemIdList(itemIds);
        }

        //3. 远程调用用户服务，虚拟货品发货
        Result result = userFeignClient.savePaidRecord(userPaidRecordVo);
        if (!result.getCode().equals(200)){
            throw new RuntimeException("虚拟商品发货失败");
        }


    }

    /**
     *  生成唯一订单编号
     * @return
     */
    private String generateOrderNo() {
        //1. 时间戳
        String dateStr = DateUtil.today().replaceAll("-", "");

        //2. 雪花算法
        String snowStr = IdUtil.getSnowflake(1, 1).nextIdStr();

        //3. 拼接
        String orderNo = dateStr + snowStr;
        return orderNo;
    }


}
