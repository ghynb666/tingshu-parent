package com.atguigu.tingshu.payment.service;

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
}
