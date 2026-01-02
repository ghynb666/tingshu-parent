package com.atguigu.tingshu.user.strategy.impl;

import cn.hutool.core.date.DateUtil;
import com.atguigu.tingshu.model.user.UserInfo;
import com.atguigu.tingshu.model.user.UserVipService;
import com.atguigu.tingshu.model.user.VipServiceConfig;
import com.atguigu.tingshu.user.mapper.UserInfoMapper;
import com.atguigu.tingshu.user.mapper.UserVipServiceMapper;
import com.atguigu.tingshu.user.mapper.VipServiceConfigMapper;
import com.atguigu.tingshu.user.service.UserInfoService;
import com.atguigu.tingshu.user.strategy.PaidRecordStrategy;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import com.atguigu.tingshu.vo.user.UserPaidRecordVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * ClassName:VIPPaidRecordStrategy
 * Package:com.atguigu.tingshu.user.strategy.impl
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2026/1/2 22:02
 * @Version 1.0
 */
@Component("1003")
public class VIPPaidRecordStrategy implements PaidRecordStrategy {

    @Autowired
    private UserVipServiceMapper userVipServiceMapper;

    @Autowired
    private UserInfoMapper userInfoMapper;

    @Autowired
    private VipServiceConfigMapper vipServiceConfigMapper;

    @Override
    public void handlerPaidRecord(UserPaidRecordVo userPaidRecordVo) {
        //1. 现根据订单编号来查询当前订单是否已经处理过
        Long count = userVipServiceMapper.selectCount(new LambdaQueryWrapper<UserVipService>()
                .eq(UserVipService::getUserId, userPaidRecordVo.getUserId()));
        if (count > 0) {
            return;
        }

        //2. 保存本地购买记录
        UserVipService userVipService = new UserVipService();
        //2.1 校验当前用户是否是会员
        UserInfo userInfoVo = userInfoMapper.selectById(userPaidRecordVo.getUserId());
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

    }
}
