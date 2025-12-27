package com.atguigu.tingshu.user.api;

import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.user.UserListenProcess;
import com.atguigu.tingshu.user.service.UserListenProcessService;
import com.atguigu.tingshu.vo.user.UserListenProcessVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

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

	/**
	 * 更新播放进度
	 * @param userListenProcessVo
	 * @return
	 */
	@PostMapping("/userListenProcess/updateListenProcess")
	@Operation(summary = "更新播放进度")
	@GuiguLogin(required = false)
	public Result updateListenProcess(@RequestBody UserListenProcessVo userListenProcessVo) {
		Long userId = AuthContextHolder.getUserId();
		if (userId != null) {
			userListenProcessService.updateListenProcess(userId,userListenProcessVo);
		}
		return Result.ok();
	}

	@GetMapping("/userListenProcess/getLatelyTrack")
	@Operation(summary = "获取用户最近一次播放记录")
	@GuiguLogin
	public Result<Map<String,Long>> getLatelyTrack() {
		Long userId = AuthContextHolder.getUserId();
	   Map<String,Long> map	= userListenProcessService.getLatelyTrack(userId);
		return Result.ok(map);
	}

}

