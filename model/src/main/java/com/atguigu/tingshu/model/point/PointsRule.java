package com.atguigu.tingshu.model.point;

import com.atguigu.tingshu.model.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "积分规则")
@TableName("points_rule")
public class PointsRule extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "规则名称")
    @TableField("rule_name")
    private String ruleName;

    @Schema(description = "规则类型（1：固定比例，2：阶梯比例）")
    @TableField("rule_type")
    private Integer ruleType;

    @Schema(description = "返还比例")
    @TableField("ratio")
    private BigDecimal ratio;

    @Schema(description = "最小金额")
    @TableField("min_amount")
    private BigDecimal minAmount;

    @Schema(description = "最大金额")
    @TableField("max_amount")
    private BigDecimal maxAmount;

    @Schema(description = "状态（0：禁用，1：启用）")
    @TableField("status")
    private Integer status;
}