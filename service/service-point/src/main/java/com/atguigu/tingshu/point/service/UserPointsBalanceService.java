package com.atguigu.tingshu.point.service;

import com.atguigu.tingshu.model.point.UserPointsBalance;
import com.baomidou.mybatisplus.extension.service.IService;

public interface UserPointsBalanceService extends IService<UserPointsBalance> {

    /**
     * 根据用户ID查询积分余额
     * @param userId 用户ID
     * @return 用户积分余额
     */
    UserPointsBalance getUserPointsBalanceByUserId(Long userId);
}
