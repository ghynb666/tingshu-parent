package com.atguigu.tingshu.account.service;

import com.atguigu.tingshu.model.account.UserAccount;
import com.atguigu.tingshu.vo.account.AccountDeductVo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;
import java.util.Map;

public interface UserAccountService extends IService<UserAccount> {

    /**
     * 初始化用户账户
     * @param accountMap
     */
    void initAccount(Map accountMap);

    /**
     * 记录账户变动日志
     * @param userId
     * @param title
     * @param accountTradeTypeDeposit
     * @param amount
     * @param orderNo
     */
    void saveUserAccountDetail(Long userId, String title, String accountTradeTypeDeposit, BigDecimal amount, String orderNo);

    /**
     * 获取账户可用余额
     * @param userId
     * @return
     */
    BigDecimal getAvailableAmount(Long userId);

    /**
     * 检查余额及扣减余额
     * @param accountDeductVo
     */
    void checkAndDeduct(AccountDeductVo accountDeductVo);
}
