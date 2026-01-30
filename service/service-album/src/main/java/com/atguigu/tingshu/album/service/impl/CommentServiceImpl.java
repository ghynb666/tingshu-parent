package com.atguigu.tingshu.album.service.impl;

import com.atguigu.tingshu.album.mapper.CommentMapper;
import com.atguigu.tingshu.album.service.CommentService;
import com.atguigu.tingshu.common.util.MongoUtil;
import com.atguigu.tingshu.model.comment.Comment;
import com.atguigu.tingshu.model.comment.CommentPraise;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    @Transactional(rollbackFor = Exception.class)
    public void saveComment(Comment comment, Long userId, UserInfoVo userInfoVo) {
        //1. 获取集合名称
        String collectionName = MongoUtil.getCollectionName(MongoUtil.MongoCollectionEnum.COMMENT, userId);

        //2. 设置评论信息
        comment.setId(IdUtil.objectId());
        comment.setUserId(userId);
        comment.setNickname(userInfoVo.getNickname());
        comment.setAvatarUrl(userInfoVo.getAvatarUrl());
        comment.setCreateTime(new Date());
        if (comment.getPraiseCount() == null) {
            comment.setPraiseCount(0);
        }

        //3. 保存评论
        mongoTemplate.save(comment, collectionName);
    }

    @Override
    public Page<Comment> getCommentList(Integer pageNum, Integer pageSize, Long albumId, Long userId) {
        //1. 构建查询条件 - 只查询顶级评论
        Query query = new Query();
        query.addCriteria(Criteria.where("albumId").is(albumId));
        query.addCriteria(Criteria.where("replyCommentId").is(null));

        //2. 统计总的评论数
        String collectionName = MongoUtil.getCollectionName(MongoUtil.MongoCollectionEnum.COMMENT, userId);
        long total = mongoTemplate.count(query, Comment.class, collectionName);

        //3. 设置分页和排序
        query.with(Sort.by(Sort.Direction.DESC, "createTime"));
        query.skip((long) (pageNum - 1) * pageSize).limit(pageSize);

        //4. 查询评论列表
        List<Comment> list = mongoTemplate.find(query, Comment.class, collectionName);

        //5. 设置当前用户点赞状态
        if (userId != null) {
            for (Comment comment : list) {
                comment.setIsPraise(isPraised(comment.getId(), userId));
            }
        }

        //6. 查询每个评论的前几条回复
        for (Comment comment : list) {
            List<Comment> replyList = getReplyCommentList(comment.getId(), userId, 3);
            comment.setReplyCommentList(replyList);
        }

        //7. 构建分页结果
        Page<Comment> page = new Page<>(pageNum, pageSize);
        page.setTotal(total);
        page.setRecords(list);
        return page;
    }

    @Override
    public List<Comment> getReplyCommentList(String parentCommentId, Long userId) {
        return getReplyCommentList(parentCommentId, userId, null);
    }

    /**
     * 查询回复列表（带数量限制）
     * @param parentCommentId 父评论ID
     * @param userId 当前用户ID
     * @param limit 数量限制，null表示不限制
     * @return 回复列表
     */
    private List<Comment> getReplyCommentList(String parentCommentId, Long userId, Integer limit) {
        //1. 构建查询条件
        Query query = new Query();
        query.addCriteria(Criteria.where("replyCommentId").is(parentCommentId));
        query.with(Sort.by(Sort.Direction.ASC, "createTime"));

        if (limit != null && limit > 0) {
            query.limit(limit);
        }

        //2. 查询回复列表
        String collectionName = MongoUtil.getCollectionName(MongoUtil.MongoCollectionEnum.COMMENT, userId);
        List<Comment> list = mongoTemplate.find(query, Comment.class, collectionName);

        //3. 设置当前用户点赞状态
        if (userId != null) {
            for (Comment comment : list) {
                comment.setIsPraise(isPraised(comment.getId(), userId));
            }
        }

        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean doPraise(String commentId, Long albumId, Long userId) {
        //1. 查询用户是否已点赞
        Query praiseQuery = new Query();
        praiseQuery.addCriteria(Criteria.where("commentId").is(commentId)
                .and("userId").is(userId));

        String praiseCollectionName = MongoUtil.getCollectionName(
                MongoUtil.MongoCollectionEnum.COMMENT_PRAISE, userId);
        CommentPraise existingPraise = mongoTemplate.findOne(praiseQuery,
                CommentPraise.class, praiseCollectionName);

        //2. 获取评论集合名称
        String commentCollectionName = MongoUtil.getCollectionName(
                MongoUtil.MongoCollectionEnum.COMMENT, userId);

        if (existingPraise != null) {
            //3.1 已点赞，执行取消点赞
            mongoTemplate.remove(praiseQuery, praiseCollectionName);

            //减少评论点赞数
            Update update = new Update();
            update.inc("praiseCount", -1);
            Query commentQuery = new Query();
            commentQuery.addCriteria(Criteria.where("id").is(commentId));
            mongoTemplate.updateFirst(commentQuery, update, Comment.class, commentCollectionName);

            return false; // 返回取消点赞后的状态
        } else {
            //3.2 未点赞，执行点赞
            CommentPraise praise = new CommentPraise();
            praise.setId(IdUtil.objectId());
            praise.setCommentId(commentId);
            praise.setAlbumId(albumId);
            praise.setUserId(userId);
            praise.setCreateTime(new Date());

            mongoTemplate.save(praise, praiseCollectionName);

            //增加评论点赞数
            Update update = new Update();
            update.inc("praiseCount", 1);
            Query commentQuery = new Query();
            commentQuery.addCriteria(Criteria.where("id").is(commentId));
            mongoTemplate.updateFirst(commentQuery, update, Comment.class, commentCollectionName);

            return true; // 返回点赞后的状态
        }
    }

    @Override
    public Boolean isPraised(String commentId, Long userId) {
        if (userId == null) {
            return false;
        }

        Query query = new Query();
        query.addCriteria(Criteria.where("commentId").is(commentId)
                .and("userId").is(userId));

        String collectionName = MongoUtil.getCollectionName(
                MongoUtil.MongoCollectionEnum.COMMENT_PRAISE, userId);

        return mongoTemplate.exists(query, collectionName);
    }
}
