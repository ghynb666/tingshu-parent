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
}