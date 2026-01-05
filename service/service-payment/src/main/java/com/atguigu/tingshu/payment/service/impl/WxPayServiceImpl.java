package com.atguigu.tingshu.payment.service.impl;

import cn.hutool.core.util.IdUtil;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.model.payment.PaymentInfo;
import com.atguigu.tingshu.payment.config.WxPayV3Config;
import com.atguigu.tingshu.payment.service.PaymentInfoService;
import com.atguigu.tingshu.payment.service.WxPayService;
import com.atguigu.tingshu.payment.util.PayUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.payments.jsapi.model.*;
import com.wechat.pay.java.service.payments.model.Transaction;
import com.wechat.pay.java.service.payments.model.TransactionAmount;
import com.wechat.pay.java.service.payments.model.TransactionPayer;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class WxPayServiceImpl implements WxPayService {

	@Autowired
	private PaymentInfoService paymentInfoService;

    @Autowired
    private WxPayV3Config wxPayV3Config;

    @Autowired
    private RSAAutoCertificateConfig rsaAutoCertificateConfig;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 微信下单
     * @param paymentType
     * @param orderNo
     * @return
     */
    @Override
    public Map<String, String> createJsapi(String paymentType, String orderNo) {
        try {
            //在调用微信支付前，先保存本地支付记录
            PaymentInfo paymentInfo = paymentInfoService.savePaymentInfo(paymentType, orderNo);

            //幂等性校验，防止支付单重复提交
            if (SystemConstant.PAYMENT_STATUS_PAID.equals(paymentInfo.getPaymentStatus())) {
                throw new RuntimeException("当前支付单已经提交，请勿重复提交");
            }

            // 2. 创建微信支付JSAPI业务对象（使用自动证书配置）
            JsapiServiceExtension service = new JsapiServiceExtension.Builder().config(rsaAutoCertificateConfig).build();

            //3. 构建预下单请求对象
            PrepayRequest prepayRequest = new PrepayRequest();

            //3.1 封装请求对象参数
            //金额
            Amount amount = new Amount();
            amount.setCurrency("CNY");
            amount.setTotal(1);
            prepayRequest.setAmount(amount);

            //基础参数
            prepayRequest.setAppid(wxPayV3Config.getAppid());
            prepayRequest.setMchid(wxPayV3Config.getMerchantId());
            prepayRequest.setDescription(paymentInfo.getContent());
            prepayRequest.setNotifyUrl(wxPayV3Config.getNotifyUrl());
            prepayRequest.setOutTradeNo(orderNo);

            //3.2 设置支付者信息
            Payer payer = new Payer();
            payer.setOpenid("odo3j4qp-wC3HVq9Z_D9C0cOr0Zs");
            prepayRequest.setPayer(payer);

            //4. 向微信支付接口发起请求
            PrepayWithRequestPaymentResponse response = service.prepayWithRequestPayment(prepayRequest);

            //5. 解析响应
            if (response != null){
                Map<String,String> map = new HashMap<>();
                map.put("timeStamp",response.getAppId());
                map.put("package",response.getPackageVal());
                map.put("paySign",response.getPaySign());
                map.put("signType",response.getSignType());
                map.put("nonceStr",response.getNonceStr());
                return map;
            }
            return null;
        } catch (RuntimeException e) {
            log.error("创建微信支付JSAPI参数失败", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 微信支付状态查询
     * @param orderNo
     * @return
     */
    @Override
    public boolean queryPayStatus(String orderNo) {
        /*//1. 创建微信支付JSAPI业务对象
        JsapiServiceExtension service = new JsapiServiceExtension.Builder().config(rsaAutoCertificateConfig).build();

        //2. 构建查询请求
        QueryOrderByOutTradeNoRequest request = new QueryOrderByOutTradeNoRequest();
        request.setMchid(wxPayV3Config.getMerchantId());
        request.setOutTradeNo(orderNo);

        try {
            //3. 调用查询接口
            Transaction transaction = service.queryOrderByOutTradeNo(request);

            if (transaction != null){
                //4. 判断交易状态
                if (transaction.getTradeState() == Transaction.TradeStateEnum.SUCCESS){
                    //5. 校验交易金额
                    Integer payerTotal = transaction.getAmount().getPayerTotal();
                    if (1 == payerTotal.intValue()){
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            log.error("查询微信支付状态失败,{}",e.getMessage());
        }
        return false;*/

        /**
         * 模拟支付成功，主动查询支付状态
         */
        try {
            //1. 查询本地交易记录
            PaymentInfo paymentInfo = paymentInfoService.getOne(new LambdaQueryWrapper<PaymentInfo>()
                    .eq(PaymentInfo::getOrderNo, orderNo));

            //2. 判断是否存在本地记录
            if (paymentInfo == null) {
                log.error("[模拟支付]交易记录不存在: {}", orderNo);
                return false;
            }

            //3. 判断当前本地交易记录是否已经成功
            if (SystemConstant.PAYMENT_STATUS_PAID.equals(paymentInfo.getPaymentStatus())) {
                log.info("[模拟支付]订单已支付: {}", orderNo);
                return true;
            }

            //4. 构建完整的transaction对象
            Transaction transaction = this.buildMockTransaction(orderNo,paymentInfo);

            //5. 更新本地交易记录状态
            paymentInfoService.handlerPaymentInfo(transaction);

            log.info("[模拟支付]支付成功: {}, 微信交易号: {}", orderNo, transaction.getTransactionId());
            return true;
        } catch (Exception e) {
            log.error("[模拟支付]处理异常: {}", orderNo, e);
            return false;
        }
    }

    /**
     * 提供给微信支付调用：用户微信付款成功后，微信通知商户支付结果
     * @param request
     * @return
     */
    @Override
    public Map<String, String> notify(HttpServletRequest request) {
        //1. 验签
        String signature = request.getHeader("Wechatpay-Signature");
        String serial = request.getHeader("Wechatpay-Serial");
        String nonce = request.getHeader("Wechatpay-Nonce");
        String timestamp = request.getHeader("Wechatpay-Timestamp");
        String signaureType = request.getHeader("Wechatpay-Signature-Type");

        //2. 获取请求体
        String body = PayUtil.readData(request);

        //3. 解密参数
        //3.1 构建验签参数对象
        RequestParam requestParam = new  RequestParam.Builder()
                .signature(signature)
                .serialNumber(serial)
                .nonce(nonce)
                .timestamp(timestamp)
                .body(body)
                .build();

        //3.2 初始化解析器进行解析
        NotificationParser parser = new NotificationParser(rsaAutoCertificateConfig);
        Transaction transaction = parser.parse(requestParam, Transaction.class);

        //4. 幂等性处理
        if (transaction != null) {
            //4.1 使用redis setNX实现简易的分布式锁
            String transactionId = transaction.getTransactionId();
            String lockKey = "payment:notify:" + transactionId;
            Boolean ifAbsent = redisTemplate.opsForValue().setIfAbsent(lockKey, transactionId, 25, TimeUnit.HOURS);
            if (ifAbsent) {
                //4.2 比对金额
                try {
                    if (transaction.getAmount().getTotal().intValue() == 1){
                        //5. 更新本地交易记录的订单或者充值记录的状态，分布式事务问题
                        paymentInfoService.handlerPaymentInfo(transaction);

                        //6. 返回微信支付成功的响应
                        Map<String, String> map = new HashMap<>();
                        map.put("code","SUCCESS");
                        map.put("message","成功");
                        return map;
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                } finally {
                    redisTemplate.delete(lockKey);
                }
            }
        }
        return null;
    }

    /**
     * 构建模拟的Transaction对象
     * @param orderNo
     * @param paymentInfo
     * @return
     */
    private Transaction buildMockTransaction(String orderNo, PaymentInfo paymentInfo) {
        //1. 构建模拟的Transaction对象
        Transaction transaction = new Transaction();

        //2. 设置基础信息
        transaction.setOutTradeNo(orderNo);
        transaction.setTransactionId("wx" + IdUtil.getSnowflakeNextId());
        transaction.setTradeState(Transaction.TradeStateEnum.SUCCESS);
        transaction.setTradeType(Transaction.TradeTypeEnum.JSAPI);
        transaction.setMchid(wxPayV3Config.getMerchantId());
        transaction.setAppid(wxPayV3Config.getAppid());

        //3. 金额数据
        TransactionAmount transactionAmount = new TransactionAmount();
        transactionAmount.setCurrency("CNY");
        transactionAmount.setPayerTotal(1);
        transactionAmount.setTotal(1);
        transaction.setAmount(transactionAmount);

        //4. 支付者信息
        TransactionPayer payer = new TransactionPayer();
        payer.setOpenid("odo3j4qp-wC3HVq9Z_D9C0cOr0Zs");
        transaction.setPayer(payer);

        return transaction;
    }
}
