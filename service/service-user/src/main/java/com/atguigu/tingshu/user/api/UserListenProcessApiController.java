package com.atguigu.tingshu.user.api;

import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.user.service.UserListenProcessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@Tag(name = "用户声音播放进度管理接口")
@RestController
@RequestMapping("api/user")
@SuppressWarnings({"all"})
public class UserListenProcessApiController {

	@Autowired
	private UserListenProcessService userListenProcessService;

	/**
	 * 查询当前用户指定声音播放进度
	 * @param trackId
	 * @return
	 */
	@GetMapping("/userListenProcess/getTrackBreakSecond/{trackId}")
	@Operation(summary = "查询当前用户指定声音播放进度")
	@GuiguLogin(required = false)
	public Result<BigDecimal> getTrackBreakSecond(@PathVariable("trackId") String trackId) {
		Long userId = AuthContextHolder.getUserId();
		if (userId != null) {
			BigDecimal trackBreakSecond = userListenProcessService.getTrackBreakSecond(trackId,userId);
			return Result.ok(trackBreakSecond);
		}
		return Result.ok(new BigDecimal(0.00));
	}

}

