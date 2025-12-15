package com.atguigu.tingshu.album.api;

import com.atguigu.tingshu.album.service.TrackInfoService;
import com.atguigu.tingshu.album.service.VodService;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.model.album.TrackInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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

}

