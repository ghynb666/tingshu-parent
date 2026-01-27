package com.atguigu.tingshu.album.mapper;

import com.atguigu.tingshu.model.comment.Comment;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * ClassName:CommentMapper
 * Package:com.atguigu.tingshu.album.mapper
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2026/1/26 23:04
 * @Version 1.0
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
