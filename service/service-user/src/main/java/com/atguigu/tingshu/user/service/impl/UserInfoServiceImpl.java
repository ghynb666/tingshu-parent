package com.atguigu.tingshu.user.service.impl;


import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.atguigu.tingshu.album.AlbumFeignClient;
import com.atguigu.tingshu.common.annotation.GuiguCache;
import com.atguigu.tingshu.common.constant.RedisConstant;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.common.rabbit.constant.MqConst;
import com.atguigu.tingshu.common.rabbit.service.RabbitService;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.model.user.*;
import com.atguigu.tingshu.user.mapper.*;
import com.atguigu.tingshu.user.service.UserInfoService;
import com.atguigu.tingshu.user.strategy.PaidRecordStrategy;
import com.atguigu.tingshu.user.strategy.factory.StrategyFactory;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import com.atguigu.tingshu.vo.user.UserPaidRecordVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@SuppressWarnings({"all"})
@RequiredArgsConstructor
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements UserInfoService {

	@Autowired
	private UserInfoMapper userInfoMapper;

    @Autowired
    private WxMaService wxMaService;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private RabbitService rabbitService;

    @Autowired
    private UserPaidAlbumMapper userPaidAlbumMapper;

    @Autowired
    private UserPaidTrackMapper userPaidTrackMapper;

    @Autowired
    private UserVipServiceMapper userVipServiceMapper;

    @Autowired
    private VipServiceConfigMapper vipServiceConfigMapper;

    @Autowired
    private AlbumFeignClient albumFeignClient;

    @Autowired
    private StrategyFactory strategyFactory;

    private static final int PAID = 1;
    private static final int UNPAID = 0;

    /**
     * 微信授权登录
     * @param code
     * @return
     */
    @Override
    public Map<String, String> wxLogin(String code) {
        try {
            // //1.根据小程序提交code再加appid+appsecret获取微信账户唯一标识 wxOpenId
            WxMaJscode2SessionResult sessionInfo = wxMaService.getUserService().getSessionInfo(code);
            //获取openID
            String openid = sessionInfo.getOpenid();

            //根据微信用户唯一标识查询用户记录
            UserInfo userInfo = userInfoMapper.selectOne(new LambdaQueryWrapper<UserInfo>()
                    .eq(UserInfo::getWxOpenId, openid));

            //3.判断当前用户记录是否存在
            //3.1若不存在，则需要在用户表中插入新的记录，以及通过mq异步向账户表中初始化信息记录
            if (userInfo == null) {
                userInfo = new UserInfo();
                userInfo.setWxOpenId(openid);
                userInfo.setNickname(IdUtil.nanoId());
                userInfo.setAvatarUrl("http://192.168.13.128:9001/tingshu/2025-12-16/eba0cde3-96e4-4577-ab01-431379781e46.jpg");
                userInfoMapper.insert(userInfo);

                //通过mq向账户表中插入新的记录，确保最终一致性
                Map<String,Object> accountMap = new HashMap<>();
                accountMap.put("userId", userInfo.getId());
                accountMap.put("title","首次登录赠送体验金");
                accountMap.put("amount",new BigDecimal(10));
                accountMap.put("orderNo", String.valueOf(IdUtil.getSnowflakeNextId()));
                rabbitService.sendMessage(MqConst.EXCHANGE_USER,MqConst.ROUTING_USER_REGISTER,accountMap);
            }
            //生成令牌，同时将用户的相关初始信息放入redis
            String token = IdUtil.randomUUID();
            String loginKey = RedisConstant.USER_LOGIN_KEY_PREFIX + token;
            UserInfoVo userInfoVo = BeanUtil.copyProperties(userInfo, UserInfoVo.class);
            redisTemplate.opsForValue().set(loginKey,userInfoVo,RedisConstant.USER_LOGIN_KEY_TIMEOUT, TimeUnit.SECONDS);

            //封装token返回给客户端
            Map<String, String> map = new HashMap<>();
            map.put("token", token);
            return map;
        } catch (WxErrorException e) {
            log.error("微信小程序授权失败，{}",e.getMessage());
        }
        return null;
    }

    /**
     * 更新用户信息
     * @param userInfoVo
     */
    @Override
    public void updateUser(UserInfoVo userInfoVo,Long userId) {
        UserInfo userInfo = BeanUtil.copyProperties(userInfoVo, UserInfo.class);
        userInfo.setId(userId);
        userInfoMapper.updateById(userInfo);
    }

    /**
     * 获取用户基本信息
     * @param userId
     * @return
     */
    @Override
    @GuiguCache(prefix = "user:")
    public UserInfoVo getUserInfo(Long userId) {
        UserInfo userInfo = userInfoMapper.selectById(userId);
        UserInfoVo userInfoVo = BeanUtil.copyProperties(userInfo, UserInfoVo.class);
        return userInfoVo;
    }

    /**
     * 获取用户声音列表付费情况
     * @param userId
     * @param albumId
     * @return
     */
    @Override
    public Map<Long, Integer> userIsPaidTrack(Long userId, Long albumId, List<Long> needCheckBuyStateTrackIds) {
        Map<Long, Integer> map = new HashMap<>(needCheckBuyStateTrackIds.size());

        //1.查询用户是否购买了专辑
        Long count = userPaidAlbumMapper.selectCount(new LambdaQueryWrapper<UserPaidAlbum>()
                .eq(UserPaidAlbum::getUserId, userId)
                .eq(UserPaidAlbum::getAlbumId, albumId));
        //2. 判断结果是否大于0
        if (count > 0) {
            for (Long needCheckBuyStateTrackId : needCheckBuyStateTrackIds) {
                map.put(needCheckBuyStateTrackId, PAID);
            }
            return map;
        }

        //查询单声音购买记录
        List<UserPaidTrack> userPaidTrackList = userPaidTrackMapper.selectList(new LambdaQueryWrapper<UserPaidTrack>()
                .eq(UserPaidTrack::getUserId, userId)
                .eq(UserPaidTrack::getAlbumId, albumId)
                .select(UserPaidTrack::getTrackId));

        //空集合，未购买任何一个音频
        if (CollUtil.isEmpty(userPaidTrackList)) {
            for (Long needCheckBuyStateTrackId : needCheckBuyStateTrackIds) {
                map.put(needCheckBuyStateTrackId, UNPAID);
            }
            return map;
        }

        //先将声音集合转换为声音id集合
        Set<Long> userPaidTrackIdSet  = userPaidTrackList.stream()
                .map(UserPaidTrack::getTrackId)
                .collect(Collectors.toSet());


        //逐一对比
        map = needCheckBuyStateTrackIds.stream()
                .collect(Collectors.toMap(
                        trackId -> trackId,
                        trackId -> userPaidTrackIdSet.contains(trackId) ? PAID : UNPAID));

        return map;
    }

    /**
     * 判断用户是否购买过指定专辑
     * @param albumId
     * @return
     */
    @Override
    public Boolean isPaidAlbum(Long albumId) {
        Long userId = AuthContextHolder.getUserId();
        Long count = userPaidAlbumMapper.selectCount(new LambdaQueryWrapper<UserPaidAlbum>()
                .eq(UserPaidAlbum::getUserId, userId)
                .eq(UserPaidAlbum::getAlbumId, albumId));
        if(count > 0){
            return true;
        }
        return false;
    }

    /**
     * 根据专辑id+用户ID获取用户已购买声音id列表
     * @param albumId
     * @param userId
     * @return
     */
    @Override
    public List<Long> findUserPaidTrackList(Long albumId, Long userId) {
        List<UserPaidTrack> userPaidTrackList = userPaidTrackMapper.selectList(new LambdaQueryWrapper<UserPaidTrack>()
                .eq(UserPaidTrack::getUserId, userId)
                .eq(UserPaidTrack::getAlbumId, albumId)
                .select(UserPaidTrack::getTrackId));
        if (CollUtil.isNotEmpty(userPaidTrackList)){
            List<Long> trackIds = userPaidTrackList.stream()
                    .map(UserPaidTrack::getTrackId)
                    .collect(Collectors.toList());
            return trackIds;
        }
        return null;
    }

    /**
     * 新增用户购买记录
     * @param userPaidRecordVo
     */
    @Override
    public void savePaidRecord(UserPaidRecordVo userPaidRecordVo) {
        /*String itemType = userPaidRecordVo.getItemType();


        if (itemType.equals(SystemConstant.ORDER_ITEM_TYPE_VIP)){
            //1. 现根据订单编号来查询当前订单是否已经处理过
            Long count = userVipServiceMapper.selectCount(new LambdaQueryWrapper<UserVipService>()
                    .eq(UserVipService::getUserId, userPaidRecordVo.getUserId()));
            if (count > 0) {
                return;
            }

            //2. 保存本地购买记录
            UserVipService userVipService = new UserVipService();
            //2.1 校验当前用户是否是会员
            UserInfoVo userInfoVo = getUserInfo(userPaidRecordVo.getUserId());
            Boolean isVip = false;
            if (userInfoVo.getIsVip().intValue() == 1 && userInfoVo.getVipExpireTime().after(new Date())){
                isVip = true;
            }
            //获取当前要购买的会员套餐
            VipServiceConfig vipServiceConfig = vipServiceConfigMapper.selectById(userPaidRecordVo.getItemIdList().get(0));
            Integer serviceMonth = vipServiceConfig.getServiceMonth(); //会员服务时长（月）

            Date startTime = new Date();
            //计算VIP会员的过期时间
            if (!isVip){
                //当前用户不是会员
                userVipService.setStartTime(startTime);
                userVipService.setExpireTime(DateUtil.offsetMonth(startTime, serviceMonth));
            }else {
                //是会员，续期会员
                startTime = DateUtil.offsetDay(userInfoVo.getVipExpireTime(), 1);
                userVipService.setStartTime(startTime);
                userVipService.setExpireTime(DateUtil.offsetDay(startTime, serviceMonth));
            }

            userVipService.setOrderNo(userPaidRecordVo.getOrderNo());
            userVipService.setUserId(userPaidRecordVo.getUserId());

            //向user_vip_service新增一条数据
            userVipServiceMapper.insert(userVipService);

            //更新用户关于会员的相关信息
            UserInfo userInfo = new UserInfo();
            userInfo.setId(userPaidRecordVo.getUserId());
            userInfo.setIsVip(1);
            userInfo.setVipExpireTime(userVipService.getExpireTime());
            userInfoMapper.updateById(userInfo);

        } else if (itemType.equals(SystemConstant.ORDER_ITEM_TYPE_TRACK)) {
            //通过订单号来进行幂等性校验
            Long count = userPaidTrackMapper.selectCount(new LambdaQueryWrapper<UserPaidTrack>()
                    .eq(UserPaidTrack::getUserId, userPaidRecordVo.getUserId()));
            if (count > 0) {
                return;
            }
            //获取要购买的声音列表
            List<Long> itemIdList = userPaidRecordVo.getItemIdList();

            //获取当前要购买的声音隶属于哪个专辑
            TrackInfo trackInfo = albumFeignClient.getTrackInfo(itemIdList.get(0)).getData();
            Long albumId = trackInfo.getAlbumId();

            //批量插入user_paid_track表
            itemIdList.stream().forEach(itemId -> {
                UserPaidTrack userPaidTrack = new UserPaidTrack();
                userPaidTrack.setUserId(userPaidRecordVo.getUserId());
                userPaidTrack.setTrackId(itemId);
                userPaidTrack.setAlbumId(albumId);
                userPaidTrack.setOrderNo(userPaidRecordVo.getOrderNo());
                userPaidTrackMapper.insert(userPaidTrack);
            });

        } else if (itemType.equals(SystemConstant.ORDER_ITEM_TYPE_ALBUM)) {
            //根据订单号进行幂等性校验
            Long count = userPaidAlbumMapper.selectCount(new LambdaQueryWrapper<UserPaidAlbum>()
                    .eq(UserPaidAlbum::getUserId, userPaidRecordVo.getUserId()));
            if (count > 0) {
                return;
            }

            //插入专辑购买记录
            if (CollUtil.isNotEmpty(userPaidRecordVo.getItemIdList())){
                Long albumId = userPaidRecordVo.getItemIdList().get(0);
                UserPaidAlbum userPaidAlbum = new UserPaidAlbum();
                userPaidAlbum.setUserId(userPaidRecordVo.getUserId());
                userPaidAlbum.setAlbumId(albumId);
                userPaidAlbum.setOrderNo(userPaidRecordVo.getOrderNo());
                userPaidAlbumMapper.insert(userPaidAlbum);
            }
        }*/

        //------------------------改造为策略模式--------------------------
        PaidRecordStrategy strategy = strategyFactory.getStrategy(userPaidRecordVo.getItemType());

        strategy.handlerPaidRecord(userPaidRecordVo);

    }

    /**
     * 更新VIP状态：处理过期会员
     * @param date
     */
    @Override
    public void updateVipExpireStatus(Date currentDate) {
        //直接批量更新非vip的用户的vip状态
        this.update(new LambdaUpdateWrapper<UserInfo>()
                .eq(UserInfo::getIsVip,1)
                .lt(UserInfo::getVipExpireTime,currentDate)
                .set(UserInfo::getIsVip,0));
    }
}
