package com.atguigu.tingshu.listener;

import com.atguigu.tingshu.common.constant.RedisConstant;
import com.atguigu.tingshu.model.user.UserInfo;
import io.xzxj.canal.core.annotation.CanalListener;
import io.xzxj.canal.core.listener.EntryListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * ClassName:UserListener
 * Package:com.atguigu.tingshu.listener
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2025/12/30 14:21
 * @Version 1.0
 */
@Slf4j
@CanalListener(destination = "tingshuTopic",
                schemaName = "tingshu_user",
                tableName = "user_info")
public class UserListener implements EntryListener<UserInfo> {

    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    public void update(UserInfo before, UserInfo after, Set<String> fields) {
        log.info("canal客户端监听到用户信息变动的binlog日志,{},以及变动的字段,{}",after.toString(),fields.toString());
        String redisKey = "user:" + after.getId();
        redisTemplate.delete(redisKey);
    }
}
