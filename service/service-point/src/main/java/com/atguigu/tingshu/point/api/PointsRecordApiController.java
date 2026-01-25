package com.atguigu.tingshu.point.api;

import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.model.point.PointsRecord;
import com.atguigu.tingshu.point.service.PointsRecordService;
import com.atguigu.tingshu.vo.point.PointsRecordQueryVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * ClassName: PointsRecordApiController
 * Package: com.atguigu.tingshu.point.api
 * Description: 积分变动记录管理
 *
 * @Author 郭浩宇
 * @Create 2026/1/25 21:45
 * @Version 1.0
 */
@Tag(name = "积分变动记录管理")
@RestController
@RequestMapping("/api/points/record/pointsRecord")
@SuppressWarnings({"all"})
public class PointsRecordApiController {

    @Autowired
    private PointsRecordService pointsRecordService;

    @GetMapping("/findPointsRecordPage/{page}/{limit}")
    @Operation(summary = "查询积分变动记录")
    @GuiguLogin(required = true)
    public Result<Page<PointsRecord>> findPointsRecordPage(
            @PathVariable Long page,
            @PathVariable Long limit,
            PointsRecordQueryVo pointsRecordQueryVo) {
        Page<PointsRecord> pageParam = new Page<>(page, limit);
        pageParam = (Page<PointsRecord>) pointsRecordService.findPointsRecordPage(pageParam, pointsRecordQueryVo);
        return Result.ok(pageParam);
    }
}
