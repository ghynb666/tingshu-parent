package com.atguigu.tingshu.query.comment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "评论查询参数")
public class CommentQuery {

    @Schema(description = "专辑ID", required = true)
    private Long albumId;

    @Schema(description = "父评论ID，查询顶级评论传入null，查询回复传入具体ID")
    private String replyCommentId;

    @Schema(description = "当前页码", example = "1")
    private Long page = 1L;

    @Schema(description = "每页数量", example = "10")
    private Long limit = 10L;
}