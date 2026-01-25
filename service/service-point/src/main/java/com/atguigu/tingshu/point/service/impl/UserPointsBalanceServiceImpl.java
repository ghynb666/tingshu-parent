package com.atguigu.tingshu.point.service.impl;

import com.atguigu.tingshu.model.point.UserPointsBalance;
import com.atguigu.tingshu.point.mapper.UserPointsBalanceMapper;
import com.atguigu.tingshu.point.service.UserPointsBalanceService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class UserPointsBalanceServiceImpl extends ServiceImpl<UserPointsBalanceMapper, UserPointsBalance> implements UserPointsBalanceService {

    /**
     * 根据用户ID查询积分余额
     * @param userId 用户ID
     * @return 用户积分余额
     */
    @Override
    public UserPointsBalance getUserPointsBalanceByUserId(Long userId) {
        return baseMapper.selectOne(new LambdaQueryWrapper<UserPointsBalance>()
                .eq(UserPointsBalance::getUserId, userId));
    }
}
