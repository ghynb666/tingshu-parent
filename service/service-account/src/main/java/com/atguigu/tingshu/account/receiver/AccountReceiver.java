package com.atguigu.tingshu.account.receiver;

import cn.hutool.core.collection.CollUtil;
import com.atguigu.tingshu.account.service.UserAccountService;
import com.atguigu.tingshu.common.rabbit.constant.MqConst;
import com.rabbitmq.client.Channel;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * ClassName:AccountReceiver
 * Package:com.atguigu.tingshu.account.receiver
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2025/12/17 23:59
 * @Version 1.0
 */
@Component
@Slf4j
public class AccountReceiver {

    @Autowired
    private UserAccountService userAccountService;

    @SneakyThrows
    @RabbitListener(bindings = @QueueBinding(
            exchange = @Exchange(value = MqConst.EXCHANGE_USER,durable = "true"),
            value = @Queue(value = MqConst.QUEUE_USER_REGISTER,durable = "true"),
            key = MqConst.ROUTING_USER_REGISTER
    ))
    public void registerAndInitAccount(Message message, Map accountMap, Channel channel) {
        if (CollUtil.isNotEmpty(accountMap)) {
            log.info("监听到账户初始化的消息,{}", accountMap);
            userAccountService.initAccount(accountMap);
        }

        //2.手动确认消息 参数1：为投递消息分配唯一标识 参数2：
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
    }
}
