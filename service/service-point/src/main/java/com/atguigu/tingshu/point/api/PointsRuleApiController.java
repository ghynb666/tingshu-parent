package com.atguigu.tingshu.point.api;

import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.model.point.PointsRule;
import com.atguigu.tingshu.point.service.PointsRuleService;
import com.atguigu.tingshu.vo.point.PointsRuleQueryVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName:PointsRuleApiController
 * Package:com.atguigu.tingshu.point.api
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2026/1/25 21:23
 * @Version 1.0
 */
@Tag(name = "积分规则管理")
@RestController
@RequestMapping("/api/points/rule")
@SuppressWarnings({"all"})
public class PointsRuleApiController {
    @Autowired
    private PointsRuleService pointsRuleService;


    @PostMapping("/pointsRule/findPointsRulePage/{page}/{limit}")
    @Operation(summary = "积分规则分页查询")
    @GuiguLogin(required = true)
    public Result<Page<PointsRule>> findPointsRulePage(@PathVariable Long page,
                                                       @PathVariable Long limit,
                                                       PointsRuleQueryVo pointsRuleQueryVo) {
        Page<PointsRule> pageParam = new Page<>(page, limit);
         pageParam = (Page<PointsRule>) pointsRuleService.findPointsRulePage(pageParam, pointsRuleQueryVo);
        return Result.ok(pageParam);
    }
}
