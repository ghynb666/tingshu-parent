package com.atguigu.tingshu.order.receiver;

import com.atguigu.tingshu.common.rabbit.constant.MqConst;
import com.atguigu.tingshu.order.service.OrderInfoService;
import com.rabbitmq.client.Channel;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


import static org.springframework.integration.amqp.dsl.Amqp.channel;

/**
 * ClassName:OrderReceiver
 * Package:com.atguigu.tingshu.order.receiver
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2026/1/3 19:23
 * @Version 1.0
 */
@Component
@Slf4j
public class OrderReceiver {

    @Autowired
    private OrderInfoService orderinfoService;

    @RabbitListener(queues = MqConst.QUEUE_CANCEL_ORDER)
    @SneakyThrows
    public void cancelOrder(String orderId, Channel channel, Message message) {
        if (orderId != null) {
            log.info("已经监听到消息");
            orderinfoService.cancelOrder(orderId);
        }
        // 手动ACK确认消息
        // 参数1：消息的投递标签
        // 参数2：是否批量确认
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
    }
}
