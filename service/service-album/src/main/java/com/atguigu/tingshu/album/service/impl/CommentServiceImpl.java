package com.atguigu.tingshu.album.service.impl;

import com.atguigu.tingshu.album.mapper.CommentMapper;
import com.atguigu.tingshu.album.service.CommentService;
import com.atguigu.tingshu.model.comment.Comment;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * ClassName:CommentServiceImpl
 * Package:com.atguigu.tingshu.album.service.impl
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2026/1/26 23:03
 * @Version 1.0
 */
@Slf4j
@Service
@SuppressWarnings({"all"})
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    public void saveComment(Comment comment, Long userId, UserInfoVo userInfoVo) {
        
    }
}
