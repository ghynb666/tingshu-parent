package com.atguigu.tingshu.vo.comment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "评论新增请求")
public class CommentAddVo {

    @Positive(message = "专辑ID不能为空")
    @Schema(description = "专辑id", required = true)
    private Long albumId;

    @NotEmpty(message = "评论内容不能为空")
    @Size(max = 500, message = "评论内容不能超过500字符")
    @Schema(description = "评论内容", required = true)
    private String content;

    @Schema(description = "被回复的评论id，一级评论传入null或0")
    private String replyCommentId;

    @Positive(message = "评分必须为正数")
    @Schema(description = "评论中对专辑的评分（1-10分）")
    private Integer albumCommentScore;
}