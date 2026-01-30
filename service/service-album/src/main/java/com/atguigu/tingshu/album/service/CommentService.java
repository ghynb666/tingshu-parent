package com.atguigu.tingshu.album.service;

import com.atguigu.tingshu.model.comment.Comment;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * ClassName:CommentService
 * Package:com.atguigu.tingshu.album.service
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2026/1/26 23:02
 * @Version 1.0
 */
public interface CommentService extends IService<Comment> {

    /**
     * 保存评论
     * @param comment 评论实体
     * @param userId 用户ID
     * @param userInfoVo 用户信息
     */
    void saveComment(Comment comment, Long userId, UserInfoVo userInfoVo);

    /**
     * 分页查询评论列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param albumId 专辑ID
     * @param userId 当前用户ID
     * @return 分页结果
     */
    Page<Comment> getCommentList(Integer pageNum, Integer pageSize, Long albumId, Long userId);

    /**
     * 查询评论的回复列表
     * @param parentCommentId 父评论ID
     * @param userId 当前用户ID
     * @return 回复列表
     */
    List<Comment> getReplyCommentList(String parentCommentId, Long userId);

    /**
     * 点赞或取消点赞
     * @param commentId 评论ID
     * @param albumId 专辑ID
     * @param userId 用户ID
     * @return 点赞后的状态（true=已点赞，false=已取消点赞）
     */
    Boolean doPraise(String commentId, Long albumId, Long userId);

    /**
     * 查询用户是否已点赞
     * @param commentId 评论ID
     * @param userId 用户ID
     * @return 是否已点赞
     */
    Boolean isPraised(String commentId, Long userId);
}
