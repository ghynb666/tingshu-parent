package com.atguigu.tingshu.point.api;

import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.model.point.UserPointsBalance;
import com.atguigu.tingshu.point.service.UserPointsBalanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * ClassName: UserPointsBalanceApiController
 * Package: com.atguigu.tingshu.point.api
 * Description: 用户积分余额管理
 *
 * @Author 郭浩宇
 * @Create 2026/1/25 21:40
 * @Version 1.0
 */
@Tag(name = "用户积分余额管理")
@RestController
@RequestMapping("/api/points/balance/userPointsBalance")
@SuppressWarnings({"all"})
public class UserPointsBalanceApiController {

    @Autowired
    private UserPointsBalanceService userPointsBalanceService;

    @GetMapping("/getUserPointsBalance/{userId}")
    @Operation(summary = "查询用户积分余额")
    @GuiguLogin(required = true)
    public Result<UserPointsBalance> getUserPointsBalance(@PathVariable Long userId) {
        UserPointsBalance userPointsBalance = userPointsBalanceService.getUserPointsBalanceByUserId(userId);
        return Result.ok(userPointsBalance);
    }
}
