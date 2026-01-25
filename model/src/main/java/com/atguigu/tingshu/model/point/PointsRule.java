// 文件路径：d:\develop\code\202512_project\tingshu\tingshu-parent\model\src\main\java\com\atguigu\tingshu\model\point\PointsRule.java

package com.atguigu.tingshu.model.point;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("points_rule")
public class PointsRule {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String ruleName;
    private Integer ruleType; // 1：固定比例，2：阶梯比例
    private BigDecimal ratio;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private Integer status; // 0：禁用，1：启用
    private Date createTime;
    private Date updateTime;
}