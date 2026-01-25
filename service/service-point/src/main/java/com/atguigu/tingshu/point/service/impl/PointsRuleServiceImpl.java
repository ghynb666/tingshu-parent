// PointsRuleServiceImpl.java
package com.atguigu.tingshu.point.service.impl;

import com.atguigu.tingshu.model.point.PointsRule;
import com.atguigu.tingshu.point.mapper.PointsRuleMapper;
import com.atguigu.tingshu.point.service.PointsRuleService;
import com.atguigu.tingshu.vo.point.PointsRuleQueryVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class PointsRuleServiceImpl extends ServiceImpl<PointsRuleMapper, PointsRule> implements PointsRuleService {

    /**
     * 积分规则分页查询
     * @param pageParam
     * @param pointsRuleQueryVo
     * @return
     */
    @Override
    public Page<PointsRule> findPointsRulePage(Page<PointsRule> pageParam, PointsRuleQueryVo pointsRuleQueryVo) {
        return baseMapper.selectPage(pageParam,new LambdaQueryWrapper<PointsRule>()
                .eq(pointsRuleQueryVo.getRuleType() != null, PointsRule::getRuleType, pointsRuleQueryVo.getRuleType())
                .eq(pointsRuleQueryVo.getStatus() != null, PointsRule::getStatus, pointsRuleQueryVo.getStatus()));
    }

    /**
     * 保存积分规则
     * @param pointsRule
     */
    @Override
    public void savePointsRule(PointsRule pointsRule) {
        baseMapper.insert(pointsRule);
    }

    /**
     * 更新积分规则
     * @param id
     * @param pointsRule
     */
    @Override
    public void updatePointsRule(Long id, PointsRule pointsRule) {
        PointsRule existingRule = baseMapper.selectById(id);
        if (existingRule != null) {
            pointsRule.setId(id);
            baseMapper.updateById(pointsRule);
        }
    }

    /**
     * 删除积分规则
     * @param id
     */
    @Override
    public void removePointsRule(Long id) {
        baseMapper.deleteById(id);
    }

    /**
     * 根据ID查询积分规则
     * @param id
     * @return
     */
    @Override
    public PointsRule getPointsRuleById(Long id) {
        return baseMapper.selectById(id);
    }
}