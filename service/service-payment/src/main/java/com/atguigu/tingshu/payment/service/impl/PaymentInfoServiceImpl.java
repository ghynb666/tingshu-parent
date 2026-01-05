package com.atguigu.tingshu.payment.service.impl;

import cn.hutool.core.lang.Assert;
import com.atguigu.tingshu.account.AccountFeignClient;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.common.result.Result;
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
import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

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
     *  用户付款成功后，更新本地交易记录及关联的订单或充值相关业务处理
     * @param transaction
     */
    @Override
    @GlobalTransactional(rollbackFor = Exception.class)
    public void handlerPaymentInfo(Transaction transaction) {
        //1. 更新本地交易记录的状态
        String orderNo = transaction.getOutTradeNo();
        PaymentInfo paymentInfo = this.getOne(new LambdaQueryWrapper<PaymentInfo>()
                .eq(PaymentInfo::getOrderNo, orderNo));

        //2. 状态为未支付进行处理
        if (paymentInfo != null && paymentInfo.getPaymentStatus() == SystemConstant.PAYMENT_STATUS_UNPAID) {
            //2.1 更新支付状态和回调信息
            String transactionId = transaction.getTransactionId();
            paymentInfo.setPaymentStatus(SystemConstant.PAYMENT_STATUS_PAID);
            paymentInfo.setOutTradeNo(transactionId);
            paymentInfo.setCallbackTime(new Date());
            paymentInfo.setCallbackContent(transaction.toString());
            this.updateById(paymentInfo);
        }

        //3. 根据支付类型处理后续业务
        String paymentType = paymentInfo.getPaymentType();
        if (SystemConstant.PAYMENT_TYPE_ORDER.equals(paymentType)) {
            //3.1 远程调用订单服务更新订单状态
            Result result = orderFeignClient.orderPaySuccess(orderNo);
            if (!result.getCode().equals(200)){
                throw new RuntimeException("更新订单支付成功失败!");
            }
        }else if (SystemConstant.PAYMENT_TYPE_RECHARGE.equals(paymentType)) {
            //3.2 TODO  远程调用账户服务完成充值业务
//            Result result = accountFeignClient.rechargePaySuccess(orderNo);
            /*if (!result.getCode().equals(200)){
                throw new RuntimeException("远程调用账户服务失败");
            }*/
        }
    }
}
