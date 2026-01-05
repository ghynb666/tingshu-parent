package com.atguigu.tingshu.account.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.atguigu.tingshu.account.mapper.RechargeInfoMapper;
import com.atguigu.tingshu.account.mapper.UserAccountDetailMapper;
import com.atguigu.tingshu.account.mapper.UserAccountMapper;
import com.atguigu.tingshu.account.service.RechargeInfoService;
import com.atguigu.tingshu.account.service.UserAccountService;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.model.account.RechargeInfo;
import com.atguigu.tingshu.model.account.UserAccount;
import com.atguigu.tingshu.model.account.UserAccountDetail;
import com.atguigu.tingshu.vo.account.RechargeInfoVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
@SuppressWarnings({"all"})
public class RechargeInfoServiceImpl extends ServiceImpl<RechargeInfoMapper, RechargeInfo> implements RechargeInfoService {

	@Autowired
	private RechargeInfoMapper rechargeInfoMapper;

    @Autowired
    private UserAccountService userAccountService;

    @Autowired
    private UserAccountDetailMapper userAccountDetailMapper;

    /**
     * 根据订单号获取充值信息
     * @param orderNo
     * @return
     */
    @Override
    public RechargeInfo getRechargeInfo(String orderNo) {
        RechargeInfo rechargeInfo = rechargeInfoMapper.selectOne(new LambdaQueryWrapper<RechargeInfo>()
                .eq(RechargeInfo::getOrderNo, orderNo));
        return rechargeInfo;
    }

    /**
     * 充值余额
     * @param rechargeInfoVo
     * @return
     */
    @Override
    public Map<String, String> submitRecharge(RechargeInfoVo rechargeInfoVo,Long userId) {
        //1. 构建充值信息对象
        RechargeInfo rechargeInfo = new RechargeInfo();
        rechargeInfo.setUserId(userId);
        rechargeInfo.setRechargeStatus(SystemConstant.ORDER_STATUS_UNPAID);
        rechargeInfo.setPayWay(SystemConstant.ORDER_PAY_WAY_WEIXIN);
        rechargeInfo.setRechargeAmount(rechargeInfoVo.getAmount());

        //1.1 生成唯一的订单编号
        String orderNo =
                "CZ" +
                DateUtil.today().replaceAll("-","") +
                        IdUtil.getSnowflakeNextId();
        rechargeInfo.setOrderNo(orderNo);
        //1.2 保存充值记录
        this.save(rechargeInfo);


        //2. TODO 延迟关单：参考订单支付延迟关单

        //3. 封装响应结果
        return Map.of("orderNo", orderNo);
    }

    /**
     * 在线付款成功后-更新充值状态&账户余额及新增账户变动日志
     * @param orderNo
     */
    @Override
    public void rechargePaySuccess(String orderNo) {
        //1. 更新充值状态
        RechargeInfo rechargeInfo = this.getRechargeInfo(orderNo);

        //1.1 判断当前充值状态
        if (rechargeInfo != null && rechargeInfo.getRechargeStatus().equals(SystemConstant.ORDER_STATUS_UNPAID)) {
            rechargeInfo.setRechargeStatus(SystemConstant.ORDER_STATUS_PAID);
            this.updateById(rechargeInfo);
        }

        //2. 余额变动
        BigDecimal amount = rechargeInfo.getRechargeAmount();
        userAccountService.update(new LambdaUpdateWrapper<UserAccount>()
                .eq(UserAccount::getUserId, rechargeInfo.getUserId())
                .setSql("total_amount = total_amount + "  + amount +
                        ", available_amount = available_amount + " + amount +
                        ", total_income_amount = total_income_amount + " + amount));

        //3. 新增账户变动日志
        userAccountService.saveUserAccountDetail(
                rechargeInfo.getUserId(),
                "充值" + amount,
                SystemConstant.ACCOUNT_TRADE_TYPE_DEPOSIT,
                amount,
                orderNo);
    }

    /**
     * 查询用户充值记录
     * @param userId
     * @param pageInfo
     * @param tradeType
     */
    @Override
    public void getUserAccountDetailPage(Long userId, Page pageInfo, String tradeType) {
        userAccountDetailMapper.selectPage(pageInfo, new LambdaQueryWrapper<UserAccountDetail>()
                .eq(UserAccountDetail::getUserId, userId)
                .eq(UserAccountDetail::getTradeType, tradeType)
                .select(UserAccountDetail::getOrderNo,
                        UserAccountDetail::getTradeType,
                        UserAccountDetail::getTitle,
                        UserAccountDetail::getAmount));
    }
}
