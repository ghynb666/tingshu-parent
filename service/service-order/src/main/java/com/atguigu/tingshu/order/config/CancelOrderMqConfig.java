package com.atguigu.tingshu.order.config;

import com.atguigu.tingshu.common.rabbit.constant.MqConst;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.CustomExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * ClassName:CancelOrderMqConfig
 * Package:com.atguigu.tingshu.order.config
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2026/1/3 17:11
 * @Version 1.0
 */
@Configuration
public class CancelOrderMqConfig {

    @Bean
    public Queue cancelQueue() {
        return new Queue(MqConst.QUEUE_CANCEL_ORDER, true);
    }

    /**
     * 创建延迟交换机（核心配置）
     * 使用RabbitMQ的延迟插件：rabbitmq_delayed_message_exchange
     */
    @Bean
    public CustomExchange cancelExchange() {

        Map<String,Object> args = new HashMap<>();
        // 关键配置：指定交换机内部路由类型为direct
        args.put("x-delayed-type", "direct");

        /**
         * 参数1：交换机名称
         * 参数2：交换机类型（x-delayed-message 表示延迟交换机）
         * 参数3：是否持久化
         * 参数4：是否自动删除
         * 参数5：其他参数
         */
        return new CustomExchange(
                MqConst.EXCHANGE_CANCEL_ORDER,  // 交换机名称
                "x-delayed-message",            // 延迟交换机类型
                true,                           // 持久化
                false,                          // 不自动删除
                args                            // 参数
        );
    }

    /**
     * 绑定队列到交换机
     */
    @Bean
    public Binding bindingCancel() {
        return BindingBuilder
                .bind(cancelQueue())
                .to(cancelExchange())
                .with(MqConst.ROUTING_CANCEL_ORDER)
                .noargs();
    }

}
