package com.atguigu.tingshu.payment.service.impl;

import cn.hutool.core.lang.Assert;
import com.atguigu.tingshu.account.AccountFeignClient;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.account.RechargeInfo;
import com.atguigu.tingshu.model.order.OrderInfo;
import com.atguigu.tingshu.model.payment.PaymentInfo;
import com.atguigu.tingshu.order.client.OrderFeignClient;
import com.atguigu.tingshu.payment.mapper.PaymentInfoMapper;
import com.atguigu.tingshu.payment.service.PaymentInfoService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wechat.pay.java.service.payments.model.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@SuppressWarnings({"all"})
public class PaymentInfoServiceImpl extends ServiceImpl<PaymentInfoMapper, PaymentInfo> implements PaymentInfoService {

    @Autowired
    private OrderFeignClient orderFeignClient;

    @Autowired
    private AccountFeignClient accountFeignClient;
    /**
     * 保存本地交易记录
     *
     * @param paymentType:支付类型 1301-订单 1302-充值
     * @param orderNo: 订单编号
     * @return
     */
    @Override
    public PaymentInfo savePaymentInfo(String paymentType, String orderNo) {
        PaymentInfo paymentInfo = this.getOne(new LambdaQueryWrapper<PaymentInfo>()
                .eq(PaymentInfo::getOrderNo, orderNo));
        if (paymentInfo != null) {
            return paymentInfo;
        }else {
            //不存在的情况下构建对象并插入表中
            paymentInfo = new PaymentInfo();
            paymentInfo.setUserId(AuthContextHolder.getUserId());
            paymentInfo.setOrderNo(orderNo);
            paymentInfo.setPayWay(SystemConstant.ORDER_PAY_WAY_WEIXIN);
            paymentInfo.setPaymentStatus(SystemConstant.PAYMENT_STATUS_UNPAID);
            if (SystemConstant.PAYMENT_TYPE_ORDER.equals(paymentType)) {
                OrderInfo orderInfo = orderFeignClient.getOrderInfo(orderNo).getData();
                Assert.notNull(orderInfo,"当前订单信息为空,{}",orderNo);
                //再判断当前订单状态是否为未支付
                boolean isFlag = SystemConstant.ORDER_STATUS_UNPAID.equals(orderInfo.getOrderStatus());
                Assert.state(isFlag,"当前订单状态错误");

                //封装当前支付信息的金额和内容
                paymentInfo.setAmount(orderInfo.getOrderAmount());
                paymentInfo.setContent(orderInfo.getOrderTitle());
            } else if (SystemConstant.PAYMENT_TYPE_RECHARGE.equals(paymentType)) {
                RechargeInfo rechargeInfo = accountFeignClient.rechargeInfo(orderNo).getData();
                Assert.notNull(rechargeInfo,"当前充值信息记录不存在,{}",orderNo);
                //校验充值信息记录的状态
                boolean isFlag = SystemConstant.ORDER_STATUS_UNPAID.equals(rechargeInfo.getRechargeStatus());
                Assert.state(isFlag,"当前充值信息记录的状态不正确");
                paymentInfo.setAmount(rechargeInfo.getRechargeAmount());
                paymentInfo.setContent("用户充值" + rechargeInfo.getRechargeAmount());
            }
            this.save(paymentInfo);
        }
        return paymentInfo;
    }

    /**
     * TODO 用户付款成功后，更新本地交易记录及关联的订单或充值相关业务处理
     * @param transaction
     */
    @Override
    public void handlerPaymentInfo(Transaction transaction) {

    }
}
