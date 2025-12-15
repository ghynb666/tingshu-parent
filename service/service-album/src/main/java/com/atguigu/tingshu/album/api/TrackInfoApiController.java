package com.atguigu.tingshu.album.api;

import com.atguigu.tingshu.album.service.TrackInfoService;
import com.atguigu.tingshu.album.service.VodService;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.query.album.TrackInfoQuery;
import com.atguigu.tingshu.vo.album.TrackListVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
		//TODO 上传声音至云点播服务
		Map<String,String> mediaMap = vodService.uploadTrack(file);
		return Result.ok(mediaMap);
	}

	@PostMapping("/trackInfo/saveTrackInfo")
	@Operation(summary = "保存声音")
	public Result saveTrackInfo(@RequestBody TrackInfo trackInfo) {
		trackInfoService.saveTrackInfo(trackInfo);
		return Result.ok();
	}

	@PostMapping("/trackInfo/findUserTrackPage/{page}/{limit}")
	@Operation(summary = "查询专辑声音分页列表")
	public Result<Page<TrackListVo>> findAlbumTrackPage(@PathVariable("page")Integer page,
														@PathVariable("limit")Integer limit,
														@RequestBody TrackInfoQuery trackInfoQuery) {
		Page<TrackListVo> trackListVoPage = new Page<>(page,limit);
		Long userId = AuthContextHolder.getUserId();
		trackListVoPage = trackInfoService.findAlbumTrackPage(userId,trackInfoQuery,trackListVoPage);
		return Result.ok(trackListVoPage);
	}

	@GetMapping("/trackInfo/getTrackInfo/{id}")
	@Operation(summary = "查询声音信息")
	public Result<TrackInfo> getTrackInfo(@PathVariable("id") Long id) {
		 return Result.ok(trackInfoService.getById(id));
	}

}

