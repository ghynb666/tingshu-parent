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
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/pointsRule/savePointsRule")
    @Operation(summary = "新增积分规则")
    @GuiguLogin(required = true)
    public Result savePointsRule(@RequestBody PointsRule pointsRule) {
        pointsRuleService.savePointsRule(pointsRule);
        return Result.ok();
    }

    @PutMapping("/pointsRule/updatePointsRule/{id}")
    @Operation(summary = "更新积分规则")
    @GuiguLogin(required = true)
    public Result updatePointsRule(@PathVariable Long id, @RequestBody PointsRule pointsRule) {
        pointsRuleService.updatePointsRule(id, pointsRule);
        return Result.ok();
    }

    @DeleteMapping("/pointsRule/removePointsRule/{id}")
    @Operation(summary = "删除积分规则")
    @GuiguLogin(required = true)
    public Result removePointsRule(@PathVariable Long id) {
        pointsRuleService.removePointsRule(id);
        return Result.ok();
    }

    @GetMapping("/pointsRule/getPointsRule/{id}")
    @Operation(summary = "根据ID查询积分规则")
    @GuiguLogin(required = true)
    public Result<PointsRule> getPointsRule(@PathVariable Long id) {
        PointsRule pointsRule = pointsRuleService.getPointsRuleById(id);
        return Result.ok(pointsRule);
    }
}
