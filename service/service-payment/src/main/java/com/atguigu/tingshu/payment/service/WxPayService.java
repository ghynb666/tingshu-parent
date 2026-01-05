package com.atguigu.tingshu.payment.service;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

public interface WxPayService {
    /**
     * 微信下单
     * @param paymentType
     * @param orderNo
     * @return
     */
    Map<String, String> createJsapi(String paymentType, String orderNo);

    boolean queryPayStatus(String orderNo);

    /**
     * 提供给微信支付调用：用户微信付款成功后，微信通知商户支付结果
     * @param request
     * @return
     */
    Map<String, String> notify(HttpServletRequest request);
}
