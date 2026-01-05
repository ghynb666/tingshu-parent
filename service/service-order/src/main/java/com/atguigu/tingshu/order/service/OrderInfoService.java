package com.atguigu.tingshu.order.service;

import com.atguigu.tingshu.model.order.OrderInfo;
import com.atguigu.tingshu.vo.order.OrderInfoVo;
import com.atguigu.tingshu.vo.order.TradeVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

public interface OrderInfoService extends IService<OrderInfo> {

    /**
     * 订单确认(数据汇总)
     * @param tradeVo
     * @param userId
     * @return
     */
    OrderInfoVo trade(TradeVo tradeVo, Long userId);

    /**
     * 提交订单
     * @param userId
     * @param orderInfoVo
     * @return
     */
    Map<String, String> submitOrder(Long userId, OrderInfoVo orderInfoVo);

    /**
     * 校验订单号：防止重复提交
     * @param orderInfoVo
     * @param userId
     */
    void checkTradeNo(OrderInfoVo orderInfoVo, Long userId);

    /**
     * 校验签名：防止数据被篡改
     * @param orderInfoVo
     */
    void checkSign(OrderInfoVo orderInfoVo);

    /**
     * 保存订单
     * @param orderInfoVo
     * @param userId
     */
    OrderInfo saveOrderInfo(OrderInfoVo orderInfoVo, Long userId);

    /**
     * 根据订单号获取订单相关信息
     * @param orderNo
     * @return
     */
    OrderInfo getOrderInfo(String orderNo);

    /**
     * 查询当前用户订单列表（包含订单商品明细）
     * @param pageInfo
     * @param userId
     * @return
     */
    Page<OrderInfo> findUserPage(Page<OrderInfo> pageInfo, Long userId);

    /**
     * 取消订单
     * @param orderId
     */
    void cancelOrder(String orderId);

    /**
     * 更新订单状态：支付成功
     * @param orderNo
     */
    void orderPaySuccess(String orderNo);
}
