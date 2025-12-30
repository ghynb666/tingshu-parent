package com.atguigu.tingshu.listener;

import com.atguigu.tingshu.model.album.AlbumInfo;
import io.xzxj.canal.core.annotation.CanalListener;
import io.xzxj.canal.core.listener.EntryListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Set;

/**
 * ClassName:AlbumListener
 * Package:com.atguigu.tingshu.listener
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2025/12/30 14:29
 * @Version 1.0
 */
@Slf4j
@CanalListener(destination = "tingshuTopic",
schemaName = "tingshu_album",
tableName = "album_info")
public class AlbumListener implements EntryListener<AlbumInfo> {

    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    public void update(AlbumInfo before, AlbumInfo after, Set<String> fields) {
        log.info("canal客户端监听到专辑信息变动的binlog日志,{},变动的字段有,{}",after.toString(),fields.toString());
        String redisKey = "album:info:" + after.getId();
        redisTemplate.delete(redisKey);
    }
}
