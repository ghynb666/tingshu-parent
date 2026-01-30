package com.atguigu.tingshu.album.api;

import com.atguigu.tingshu.album.service.CommentService;
import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.execption.GuiguException;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.comment.Comment;
import com.atguigu.tingshu.user.client.UserFeignClient;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * ClassName:CommentApiController
 * Package:com.atguigu.tingshu.album.api
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2026/1/26 22:00
 * @Version 1.0
 */
@RestController
@Tag(name = "评论管理")
@RequestMapping("/api/comment")
@SuppressWarnings({"all"})
public class CommentApiController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private UserFeignClient userFeignClient;

    /**
     * 发布评论
     * @param comment 评论信息
     * @return 操作结果
     */
    @PostMapping("/save")
    @Operation(summary = "发布评论")
    @GuiguLogin(required = true)
    public Result<Void> saveComment(@RequestBody @Validated Comment comment) {
        Long userId = AuthContextHolder.getUserId();
        Result<UserInfoVo> userInfoVoResult = userFeignClient.getUserInfoVo(userId);
        if (userInfoVoResult.getCode() != 200 || userInfoVoResult.getData() == null) {
            throw new GuiguException(500, "获取用户信息失败");
        }
        commentService.saveComment(comment, userId, userInfoVoResult.getData());
        return Result.ok();
    }

    /**
     * 分页查询评论列表
     * @param albumId 专辑ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    @GetMapping("/list/{albumId}")
    @Operation(summary = "分页查询评论列表")
    public Result<Page<Comment>> getCommentList(
            @PathVariable("albumId") Long albumId,
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Long userId = AuthContextHolder.getUserId();
        Page<Comment> commentPage = commentService.getCommentList(pageNum, pageSize, albumId, userId);
        return Result.ok(commentPage);
    }

    /**
     * 查询评论的回复列表
     * @param parentCommentId 父评论ID
     * @return 回复列表
     */
    @GetMapping("/reply/{parentCommentId}")
    @Operation(summary = "查询回复列表")
    public Result<List<Comment>> getReplyCommentList(
            @PathVariable("parentCommentId") String parentCommentId) {
        Long userId = AuthContextHolder.getUserId();
        List<Comment> replyList = commentService.getReplyCommentList(parentCommentId, userId);
        return Result.ok(replyList);
    }

    /**
     * 点赞或取消点赞
     * @param params 包含commentId和albumId
     * @return 点赞状态和点赞数
     */
    @PostMapping("/praise")
    @Operation(summary = "点赞/取消点赞")
    @GuiguLogin(required = true)
    public Result<Map<String, Object>> doPraise(@RequestBody Map<String, Object> params) {
        Long userId = AuthContextHolder.getUserId();
        String commentId = (String) params.get("commentId");
        Long albumId = Long.valueOf(params.get("albumId").toString());

        Boolean isPraise = commentService.doPraise(commentId, albumId, userId);

        Map<String, Object> result = new HashMap<>();
        result.put("isPraise", isPraise);
        result.put("message", isPraise ? "点赞成功" : "取消点赞成功");

        return Result.ok(result);
    }

    /**
     * 查询用户是否已点赞
     * @param commentId 评论ID
     * @return 是否已点赞
     */
    @GetMapping("/isPraised/{commentId}")
    @Operation(summary = "查询是否已点赞")
    @GuiguLogin(required = true)
    public Result<Boolean> isPraised(@PathVariable("commentId") String commentId) {
        Long userId = AuthContextHolder.getUserId();
        Boolean isPraised = commentService.isPraised(commentId, userId);
        return Result.ok(isPraised);
    }
}
