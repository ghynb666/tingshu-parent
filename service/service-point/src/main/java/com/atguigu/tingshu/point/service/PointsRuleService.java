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

    /**
     * 保存积分规则
     * @param pointsRule
     */
    void savePointsRule(PointsRule pointsRule);

    /**
     * 更新积分规则
     * @param id
     * @param pointsRule
     */
    void updatePointsRule(Long id, PointsRule pointsRule);

    /**
     * 删除积分规则
     * @param id
     */
    void removePointsRule(Long id);

    /**
     * 根据ID查询积分规则
     * @param id
     * @return
     */
    PointsRule getPointsRuleById(Long id);
}