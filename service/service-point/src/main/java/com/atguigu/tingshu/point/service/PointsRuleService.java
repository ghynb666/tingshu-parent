// PointsRuleService.java
package com.atguigu.tingshu.point.service;

import com.atguigu.tingshu.model.point.PointsRule;
import com.atguigu.tingshu.vo.point.PointsRuleQueryVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

public interface PointsRuleService extends IService<PointsRule> {
    /**
     * 积分规则分页查询
     * @param pageParam
     * @param pointsRuleQueryVo
     * @return
     */
    IPage<PointsRule> findPointsRulePage(Page<PointsRule> pageParam, PointsRuleQueryVo pointsRuleQueryVo);
}