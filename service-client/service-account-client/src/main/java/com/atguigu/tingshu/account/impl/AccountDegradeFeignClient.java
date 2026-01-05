package com.atguigu.tingshu.account.impl;


import com.atguigu.tingshu.account.AccountFeignClient;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.model.account.RechargeInfo;
import com.atguigu.tingshu.vo.account.AccountDeductVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AccountDegradeFeignClient implements AccountFeignClient {
    /**
     * 检查余额及扣减余额
     * @param accountDeductVo
     * @return
     */
    @Override
    public Result checkAndDeduct(AccountDeductVo accountDeductVo) {
        log.error("检查余额及扣减余额失败");
        return null;
    }

    /**
     * 根据订单号获取充值信息
     * @param orderNo
     * @return
     */
    @Override
    public Result<RechargeInfo> rechargeInfo(String orderNo) {
        log.error("根据订单号获取充值信息失败");
        return null;
    }

    /**
     * 在线付款成功后-更新充值状态&账户余额及新增账户变动日志
     * @param orderNo
     * @return
     */
    @Override
    public Result rechargePaySuccess(String orderNo) {
        log.error("在线付款成功后-更新充值状态&账户余额及新增账户变动日志失败");
        return null;
    }
}
