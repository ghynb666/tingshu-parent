package com.atguigu.tingshu.user.api;

import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.aspect.GuiguLoginAspect;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.user.service.UserInfoService;
import com.atguigu.tingshu.vo.user.UserInfoVo;
import com.atguigu.tingshu.vo.user.UserPaidRecordVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Tag(name = "用户管理接口")
@RestController
@RequestMapping("api/user")
@SuppressWarnings({"all"})
public class UserInfoApiController {

	@Autowired
	private UserInfoService userInfoService;
    @Autowired
    private GuiguLoginAspect guiguLoginAspect;

	@GetMapping("/userInfo/getUserInfoVo/{userId}")
	@Operation(summary = "根据id查询用户基本信息")
	public Result<UserInfoVo> getUserInfoVo(@PathVariable("userId") Long userId) {
	  UserInfoVo userInfoVo	= userInfoService.getUserInfo(userId);
	  return Result.ok(userInfoVo);
	}

	/**
	 * 获取用户声音列表付费情况
	 * @param userId
	 * @param albumId
	 * @param needCheckBuyStateTrackIds
	 * @return
	 */
	@PostMapping("/userInfo/userIsPaidTrack/{userId}/{albumId}")
	@Operation(summary = "获取用户声音列表付费情况")
	@GuiguLogin(required = false)
	public Result<Map<Long,Integer>> userIsPaidTrack(@PathVariable("userId") Long userId,
													 @PathVariable("albumId") Long albumId,
													 @RequestBody List<Long> needCheckBuyStateTrackIds) {
		Map<Long,Integer> map = userInfoService.userIsPaidTrack(userId,albumId,needCheckBuyStateTrackIds);
		return Result.ok(map);
	}

	@GetMapping("/userInfo/isPaidAlbum/{albumId}")
	@Operation(summary = "判断用户是否购买过指定专辑")
	public Result<Boolean> isPaidAlbum(@PathVariable Long albumId) {
		 Boolean isPaid = userInfoService.isPaidAlbum(albumId);
		 return Result.ok(isPaid);
	}

	@GetMapping("/userInfo/findUserPaidTrackList/{albumId}")
	@Operation(summary = "根据专辑id+用户ID获取用户已购买声音id列表")
	public Result<List<Long>> findUserPaidTrackList(@PathVariable Long albumId) {
		Long userId = AuthContextHolder.getUserId();
	    List<Long> trackIds	= userInfoService.findUserPaidTrackList(albumId,userId);
		return Result.ok(trackIds);
	}

	@PostMapping("/userInfo/savePaidRecord")
	@Operation(summary = "新增用户购买记录（声音、专辑、VIP）")
	public Result savePaidRecord(@RequestBody UserPaidRecordVo userPaidRecordVo) {
		userInfoService.savePaidRecord(userPaidRecordVo);
		return Result.ok();
	}

	@GetMapping("/updateVipExpireStatus")
	@Operation(summary = "更新VIP状态：处理过期会员")
	public Result updateVipExpireStatus() {
		userInfoService.updateVipExpireStatus(new Date());
		return Result.ok();
	}
}

