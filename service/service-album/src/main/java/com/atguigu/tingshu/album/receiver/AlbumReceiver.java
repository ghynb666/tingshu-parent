package com.atguigu.tingshu.album.receiver;

import com.atguigu.tingshu.album.service.TrackInfoService;
import com.atguigu.tingshu.common.constant.RedisConstant;
import com.atguigu.tingshu.common.rabbit.constant.MqConst;
import com.atguigu.tingshu.vo.album.TrackStatMqVo;
import com.rabbitmq.client.Channel;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * ClassName:AlbumReceiver
 * Package:com.atguigu.tingshu.album.receiver
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2025/12/27 16:21
 * @Version 1.0
 */
@Component
@Slf4j
@SuppressWarnings({"all"})
public class AlbumReceiver {

    @Autowired
    private TrackInfoService trackInfoService;

    @Autowired
    private RedisTemplate redisTemplate;


    @RabbitListener(bindings = @QueueBinding(
            exchange = @Exchange(value = MqConst.EXCHANGE_TRACK,durable = "true"),
            value = @Queue(value = MqConst.QUEUE_TRACK_STAT_UPDATE,durable = "true"),
            key = MqConst.ROUTING_TRACK_STAT_UPDATE
    ))
    @SneakyThrows
    public void updateTrackPlayStatNum(Message message, Channel channel, TrackStatMqVo trackStatMqVo) {
        String trackPlayStatNumKey = "";
        try {
            log.info("监听到更新音频播放量的消息,{}", trackStatMqVo);
            //为确保消息不被重复消息，同样使用redis的setNX确保消息只被消费一次
             trackPlayStatNumKey = RedisConstant.BUSINESS_PREFIX + "_" +  trackStatMqVo.getBusinessNo();
            Boolean ifAbsent = redisTemplate.opsForValue().setIfAbsent(trackPlayStatNumKey, "", 10, TimeUnit.MINUTES);

            if (ifAbsent) {
                trackInfoService.updateStat(trackStatMqVo);
            }
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (IOException e) {
            log.error("更新音频播放量失败,{}", e.getMessage());
            redisTemplate.delete(trackPlayStatNumKey);
            channel.basicReject(message.getMessageProperties().getDeliveryTag(), true);
        }


    }
}
