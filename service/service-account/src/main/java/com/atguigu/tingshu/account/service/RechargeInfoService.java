package com.atguigu.tingshu.account.service;

import com.atguigu.tingshu.model.account.RechargeInfo;
import com.atguigu.tingshu.vo.account.RechargeInfoVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

public interface RechargeInfoService extends IService<RechargeInfo> {
    /**
     * 根据订单号获取充值信息
     * @param orderNo
     * @return
     */
    RechargeInfo getRechargeInfo(String orderNo);

    /**
     * 充值余额
     * @param rechargeInfoVo
     * @return
     */
    Map<String, String> submitRecharge(RechargeInfoVo rechargeInfoVo,Long userId);

    /**
     * 在线付款成功后-更新充值状态&账户余额及新增账户变动日志
     * @param orderNo
     */
    void rechargePaySuccess(String orderNo);

    /**
     * 查询用户充值记录
     * @param userId
     * @param pageInfo
     * @param tradeType
     */
    void getUserAccountDetailPage(Long userId, Page pageInfo, String tradeType);
}
