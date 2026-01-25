package com.atguigu.tingshu.model.point;

import com.atguigu.tingshu.model.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户积分余额")
@TableName("user_points_balance")
public class UserPointsBalance extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "积分余额")
    @TableField("points_balance")
    private Long pointsBalance;

    @Schema(description = "最后更新时间")
    @TableField("last_update_time")
    private String lastUpdateTime;
}