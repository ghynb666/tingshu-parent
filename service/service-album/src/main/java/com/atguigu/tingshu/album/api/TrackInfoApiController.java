package com.atguigu.tingshu.album.api;

import cn.hutool.core.bean.BeanUtil;
import com.atguigu.tingshu.album.service.TrackInfoService;
import com.atguigu.tingshu.album.service.VodService;
import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.query.album.TrackInfoQuery;
import com.atguigu.tingshu.vo.album.AlbumTrackListVo;
import com.atguigu.tingshu.vo.album.TrackInfoVo;
import com.atguigu.tingshu.vo.album.TrackListVo;
import com.atguigu.tingshu.vo.album.TrackStatVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Tag(name = "声音管理")
@RestController
@RequestMapping("api/album")
@SuppressWarnings({"all"})
public class TrackInfoApiController {

	@Autowired
	private TrackInfoService trackInfoService;
	@Autowired
	private VodService vodService;

	@PostMapping("/trackInfo/uploadTrack")
	@Operation(summary = "上传声音")
	public Result<Map<String,String>> uploadTrack(MultipartFile file) {
		// 上传声音至云点播服务
		Map<String,String> mediaMap = vodService.uploadTrack(file);
		return Result.ok(mediaMap);
	}

	@PostMapping("/trackInfo/saveTrackInfo")
	@Operation(summary = "保存声音")
	public Result saveTrackInfo(@RequestBody TrackInfo trackInfo) {
		trackInfoService.saveTrackInfo(trackInfo);
		return Result.ok();
	}

	/**
	 * 查询专辑声音分页列表
	 * @param page
	 * @param limit
	 * @param trackInfoQuery
	 * @return
	 */
	@PostMapping("/trackInfo/findUserTrackPage/{page}/{limit}")
	@Operation(summary = "查询当前用户专辑声音分页列表")
	@GuiguLogin
	public Result<Page<TrackListVo>> findAlbumTrackPage(@PathVariable("page")Integer page,
														@PathVariable("limit")Integer limit,
														@RequestBody TrackInfoQuery trackInfoQuery) {
		Page<TrackListVo> trackListVoPage = new Page<>(page,limit);
		Long userId = AuthContextHolder.getUserId();
		trackListVoPage = trackInfoService.findUserTrackPage(userId,trackInfoQuery,trackListVoPage);
		return Result.ok(trackListVoPage);
	}

	/**
	 * TODO 查询专辑声音分页列表
	 * @param albumId
	 * @param page
	 * @param limit
	 * @return
	 */
	@GetMapping("/trackInfo/findAlbumTrackPage/{albumId}/{page}/{limit}")
	@Operation(summary = "查询专辑声音分页列表")
	@GuiguLogin(required = false)
	public Result<Page<AlbumTrackListVo>> findAlbumTrackPage(@PathVariable("albumId")Long albumId,
															@PathVariable("page") Integer page,
															@PathVariable("limit")Integer  limit){
		Page<AlbumTrackListVo> albumTrackListVoPage = new Page<>(page,limit);
		Long userId = AuthContextHolder.getUserId();
		albumTrackListVoPage = trackInfoService.findAlbumTrackPage(userId,albumId,albumTrackListVoPage);
		return Result.ok(albumTrackListVoPage);
	}


	/**
	 * 根据声音ID查询声音信息
	 *
	 * @param id
	 * @return
	 */
	@Operation(summary = "根据声音ID查询声音信息")
	@GetMapping("/trackInfo/getTrackInfo/{id}")
	public Result<TrackInfo> getTrackInfo(@PathVariable Long id) {
		TrackInfo trackInfo = trackInfoService.getById(id);
		return Result.ok(trackInfo);
	}

	/**
	 * 修改声音信息
	 * @param id
	 * @param trackInfo
	 * @return
	 */
	@PutMapping("/trackInfo/updateTrackInfo/{id}")
	@Operation(summary = "修改声音信息")
	public Result updateTrackInfo(@PathVariable("id")Long id,@RequestBody TrackInfo trackInfo) {
		trackInfoService.updateTrackInfo(id,trackInfo);
		return Result.ok();
	}

	/**
	 * 删除声音信息
	 * @param id
	 * @return
	 */
	 @DeleteMapping("/trackInfo/removeTrackInfo/{id}")
	@Operation(summary = "删除声音信息")
	public Result removeTrackInfo(@PathVariable("id")Long id) {
		trackInfoService.removeTrackInfo(id);
		return Result.ok();
	 }

	/**
	 * 获取声音统计信息
	 * @param trackId
	 * @return
	 */
	 @GetMapping("/trackInfo/getTrackStatVo/{trackId}")
	@Operation(summary = "获取声音统计信息")
	public Result<TrackStatVo> getTrackStatVo(@PathVariable("trackId")Long trackId) {
		 TrackStatVo trackStatVo = trackInfoService.getTrackStatVo(trackId);
		 return Result.ok(trackStatVo);
	 }

	/**
	 * 基于当前选择购买起始声音得到分集购买列表
	 * @param trackId
	 * @return
	 */
	 @GuiguLogin
	 @GetMapping("/trackInfo/findUserTrackPaidList/{trackId}")
	@Operation(summary = "获取用户声音分集购买支付列表")
	public Result<List<Map<String,Object>>> findUserTrackPaidList(@PathVariable("trackId")Long trackId) {
		 Long userId = AuthContextHolder.getUserId();
		 List<Map<String,Object>> list = trackInfoService.findUserTrackPaidList(trackId,userId);
		 return Result.ok(list);
	 }

	 @GuiguLogin
	 @GetMapping("/trackInfo/findPaidTrackInfoList/{trackId}/{trackCount}")
	@Operation(summary = "根据声音ID+声音数量获取下单付费声音列表")
	public Result<List<TrackInfo>> findPaidTrackInfoList(@PathVariable("trackId")Long trackId,
														 @PathVariable("trackCount")Integer trackCount){
		 Long userId = AuthContextHolder.getUserId();
		 List<TrackInfo> trackInfoList = trackInfoService.findPaidTrackInfoList(userId,trackId,trackCount);
	 	return Result.ok(trackInfoList);
	 }

}

