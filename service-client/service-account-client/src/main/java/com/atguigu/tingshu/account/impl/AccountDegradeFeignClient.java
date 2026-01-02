package com.atguigu.tingshu.account.impl;


import com.atguigu.tingshu.account.AccountFeignClient;
import com.atguigu.tingshu.common.result.Result;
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
}
