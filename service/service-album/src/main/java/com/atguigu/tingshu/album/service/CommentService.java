package com.atguigu.tingshu.album.service;

import com.atguigu.tingshu.model.comment.Comment;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import com.baomidou.mybatisplus.extension.service.IService;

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

    void saveComment(Comment comment, Long userId, UserInfoVo userInfoVo);
}
