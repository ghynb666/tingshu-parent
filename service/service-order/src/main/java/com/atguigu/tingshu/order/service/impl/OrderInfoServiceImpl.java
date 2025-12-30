package com.atguigu.tingshu.order.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.IdUtil;
import com.atguigu.tingshu.album.AlbumFeignClient;
import com.atguigu.tingshu.common.config.redis.RedisConfig;
import com.atguigu.tingshu.common.constant.RedisConstant;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.common.execption.GuiguException;
import com.atguigu.tingshu.model.album.AlbumInfo;
import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.model.order.OrderDetail;
import com.atguigu.tingshu.model.order.OrderInfo;
import com.atguigu.tingshu.model.user.VipServiceConfig;
import com.atguigu.tingshu.order.helper.SignHelper;
import com.atguigu.tingshu.order.mapper.OrderInfoMapper;
import com.atguigu.tingshu.order.service.OrderInfoService;
import com.atguigu.tingshu.user.client.UserFeignClient;
import com.atguigu.tingshu.vo.album.TrackStatVo;
import com.atguigu.tingshu.vo.order.OrderDerateVo;
import com.atguigu.tingshu.vo.order.OrderDetailVo;
import com.atguigu.tingshu.vo.order.OrderInfoVo;
import com.atguigu.tingshu.vo.order.TradeVo;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@SuppressWarnings({"all"})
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
}
