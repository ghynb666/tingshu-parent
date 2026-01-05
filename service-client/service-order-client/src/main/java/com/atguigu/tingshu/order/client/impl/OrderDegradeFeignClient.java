package com.atguigu.tingshu.order.client.impl;


import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.model.order.OrderInfo;
import com.atguigu.tingshu.order.client.OrderFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class OrderDegradeFeignClient implements OrderFeignClient {
    /**
     * 获取订单信息
     * @param orderNo
     * @return
     */
    @Override
    public Result<OrderInfo> getOrderInfo(String orderNo) {
        log.error("获取订单信息失败");
        return null;
    }

    /**
     * 在线付款成功后-更新订单支付状态（新增购买记录）
     * @param orderNo
     * @return
     */
    @Override
    public Result orderPaySuccess(String orderNo) {
        log.error("在线付款成功后-更新订单支付状态（新增购买记录）失败");
        return null;
    }
}
