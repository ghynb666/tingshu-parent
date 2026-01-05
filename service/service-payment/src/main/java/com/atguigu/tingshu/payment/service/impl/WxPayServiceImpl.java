package com.atguigu.tingshu.payment.service.impl;

import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.model.payment.PaymentInfo;
import com.atguigu.tingshu.payment.config.WxPayV3Config;
import com.atguigu.tingshu.payment.service.PaymentInfoService;
import com.atguigu.tingshu.payment.service.WxPayService;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.payments.jsapi.model.*;
import com.wechat.pay.java.service.payments.model.Transaction;
import com.wechat.pay.java.service.payments.model.TransactionAmount;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class WxPayServiceImpl implements WxPayService {

	@Autowired
	private PaymentInfoService paymentInfoService;

    @Autowired
    private WxPayV3Config wxPayV3Config;

    @Autowired
    private RSAAutoCertificateConfig rsaAutoCertificateConfig;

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
        //1. 创建微信支付JSAPI业务对象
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
        return false;
    }
}
