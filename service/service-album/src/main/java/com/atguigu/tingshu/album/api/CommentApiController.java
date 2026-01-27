package com.atguigu.tingshu.album.api;

import com.atguigu.tingshu.album.service.CommentService;
import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.comment.Comment;
import com.atguigu.tingshu.user.client.UserFeignClient;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
@Tag(name = "CommentApi", description = "评论管理")
@RequestMapping("/api/comment")
@SuppressWarnings({"all"})
public class CommentApiController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private UserFeignClient userFeignClient;

    @PostMapping("/save")
    @Operation(summary = "发布评论")
    @GuiguLogin
    //TODO 保存评论
    public Result saveComment(@RequestBody @Validated Comment comment){
        Long userId = AuthContextHolder.getUserId();
        Result<UserInfoVo> userInfoVoResult = userFeignClient.getUserInfoVo(userId);
        if (userInfoVoResult.getCode() == 200 || userInfoVoResult.getData() == null){
            return Result.fail().message("用户信息获取失败");
        }
        commentService.saveComment(comment, userId, userInfoVoResult.getData());
        return Result.ok();
    }


}
