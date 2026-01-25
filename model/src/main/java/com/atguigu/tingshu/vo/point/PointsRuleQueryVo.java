// PointsRuleQueryVo.java
package com.atguigu.tingshu.vo.point;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "积分规则查询条件")
public class PointsRuleQueryVo {

    @Schema(description = "规则类型")
    private Integer ruleType;

    @Schema(description = "状态")
    private Integer status;
}