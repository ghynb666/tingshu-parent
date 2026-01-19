package com.atguigu.tingshu.user.api;

import cn.hutool.core.bean.BeanUtil;

import com.atguigu.tingshu.common.annotation.GuiguCache;
import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.user.UserInfo;
import com.atguigu.tingshu.user.service.UserInfoService;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "微信授权登录接口")
@RestController
@RequestMapping("/api/user/wxLogin")
@Slf4j
public class WxLoginApiController {

    @Autowired
    private UserInfoService userInfoService;

    @GetMapping("/wxLogin/{code}")
    @Operation(summary = "微信授权登录")
    public Result<Map<String,String>> wxLogin(@PathVariable String code) {
         Map<String,String> map = userInfoService.wxLogin(code);
         return Result.ok(map);
    }

    @GetMapping("/getUserInfo")
    @Operation(summary = "获取用户信息")
    @GuiguLogin(required = true)
    public Result<UserInfoVo> getUserInfo() {
        UserInfo userInfo = userInfoService.getOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getId, AuthContextHolder.getUserId()));
        if (userInfo != null) {
            UserInfoVo userInfoVo = BeanUtil.copyProperties(userInfo, UserInfoVo.class);
            return Result.ok(userInfoVo);
        }
        return Result.fail();
    }

    @PostMapping("/updateUser")
    @Operation(summary = "更新用户信息")
    @GuiguLogin(required = true)
    @GuiguCache(prefix = "userInfo:", evict = true)
    public Result updateUser(@RequestBody UserInfoVo userInfoVo) {
        Long userId = AuthContextHolder.getUserId();
        userInfoService.updateUser(userInfoVo,userId);
        return Result.ok();
    }

}
