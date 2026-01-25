package com.atguigu.tingshu.model.point;

import com.atguigu.tingshu.model.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "积分变动记录")
@TableName("points_record")
public class PointsRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "订单ID（关联业务订单）")
    @TableField("order_id")
    private Long orderId;

    @Schema(description = "积分变动量（正数为增加，负数为减少）")
    @TableField("points_change")
    private Long pointsChange;

    @Schema(description = "变动前余额")
    @TableField("before_balance")
    private Long beforeBalance;

    @Schema(description = "变动后余额")
    @TableField("after_balance")
    private Long afterBalance;

    @Schema(description = "积分类型（1：消费返还，2：积分兑换，3：活动奖励）")
    @TableField("points_type")
    private Integer pointsType;

    @Schema(description = "业务类型（1：商品购买，2：订阅，3：打赏）")
    @TableField("business_type")
    private Integer businessType;

    @Schema(description = "备注")
    @TableField("remark")
    private String remark;
}