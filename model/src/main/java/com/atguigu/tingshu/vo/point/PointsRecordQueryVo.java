package com.atguigu.tingshu.vo.point;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "积分变动记录查询条件")
public class PointsRecordQueryVo {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "积分类型（1：消费返还，2：积分兑换，3：活动奖励）")
    private Integer pointsType;

    @Schema(description = "业务类型（1：商品购买，2：订阅，3：打赏）")
    private Integer businessType;

    @Schema(description = "开始时间（格式：yyyy-MM-dd HH:mm:ss）")
    private String startTime;

    @Schema(description = "结束时间（格式：yyyy-MM-dd HH:mm:ss）")
    private String endTime;
}
