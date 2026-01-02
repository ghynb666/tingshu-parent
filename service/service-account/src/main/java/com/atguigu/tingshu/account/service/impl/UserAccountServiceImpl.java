package com.atguigu.tingshu.account.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.atguigu.tingshu.account.mapper.UserAccountDetailMapper;
import com.atguigu.tingshu.account.mapper.UserAccountMapper;
import com.atguigu.tingshu.account.service.UserAccountService;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.model.account.UserAccount;
import com.atguigu.tingshu.model.account.UserAccountDetail;
import com.atguigu.tingshu.vo.account.AccountDeductVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@Service
@SuppressWarnings({"all"})
public class UserAccountServiceImpl extends ServiceImpl<UserAccountMapper, UserAccount> implements UserAccountService {

	@Autowired
	private UserAccountMapper userAccountMapper;

    @Autowired
    private UserAccountDetailMapper userAccountDetailMapper;

    /**
     * 初始化用户账户
     * @param accountMap
     */
    @Override
    public void initAccount(Map accountMap) {
        if (CollUtil.isNotEmpty(accountMap)) {
            //1.获取从MQ中获取到参数
            Long userId = (Long) accountMap.get("userId");
            String title = (String) accountMap.get("title");
            BigDecimal amount = (BigDecimal) accountMap.get("amount");
            String orderNo = (String) accountMap.get("orderNo");
            UserAccount userAccount = new UserAccount();
            userAccount.setUserId(userId);
            userAccount.setTotalAmount(amount);
            userAccount.setLockAmount(BigDecimal.ZERO);
            userAccount.setAvailableAmount(amount);
            userAccountMapper.insert(userAccount);

            //新增账户变动日志
            this.saveUserAccountDetail(userId, title, SystemConstant.ACCOUNT_TRADE_TYPE_DEPOSIT, amount, orderNo);
        }
    }

    /**
     * 新增账户变动日志
     * @param userId
     * @param title
     * @param accountTradeTypeDeposit
     * @param amount
     * @param orderNo
     */
    @Override
    public void saveUserAccountDetail(Long userId, String title, String tradeType, BigDecimal amount, String orderNo) {
        UserAccountDetail userAccountDetail = new UserAccountDetail();
        userAccountDetail.setUserId(userId);
        userAccountDetail.setTitle(title);
        userAccountDetail.setTradeType(tradeType);
        userAccountDetail.setAmount(amount);
        userAccountDetail.setOrderNo(orderNo);
        userAccountDetailMapper.insert(userAccountDetail);
    }

    /**
     * 获取账户可用余额
     * @param userId
     * @return
     */
    @Override
    public BigDecimal getAvailableAmount(Long userId) {
        UserAccount userAccount = userAccountMapper.selectOne(new LambdaQueryWrapper<UserAccount>()
                .eq(UserAccount::getUserId, userId)
                .select(UserAccount::getAvailableAmount));
        if (userAccount != null) {
            return userAccount.getAvailableAmount();
        }
        return new BigDecimal(0.00);
    }

    /**
     * 检查余额及扣减余额
     * @param accountDeductVo
     */
    @Override
    public void checkAndDeduct(AccountDeductVo accountDeductVo) {
        //用户可用金额必须大于等于要扣减的金额
        int rows = userAccountMapper.checkAndDeduct(accountDeductVo);
        if (rows == 0){
            throw new RuntimeException("可用余额不足,仅剩余" + accountDeductVo.getAmount());
        }
        //保存交易流水记录
        this.saveUserAccountDetail(accountDeductVo.getUserId(),accountDeductVo.getContent(),SystemConstant.ACCOUNT_TRADE_TYPE_MINUS,
                accountDeductVo.getAmount(),accountDeductVo.getOrderNo());
    }
}
