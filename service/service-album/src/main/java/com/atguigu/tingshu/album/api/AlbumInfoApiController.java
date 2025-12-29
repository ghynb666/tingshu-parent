package com.atguigu.tingshu.album.api;

import com.alibaba.fastjson.JSONObject;
import com.atguigu.tingshu.album.service.AlbumInfoService;
import com.atguigu.tingshu.album.service.BaseCategoryService;
import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.album.AlbumInfo;
import com.atguigu.tingshu.model.album.BaseAttribute;
import com.atguigu.tingshu.model.album.BaseCategoryView;
import com.atguigu.tingshu.query.album.AlbumInfoQuery;
import com.atguigu.tingshu.vo.album.AlbumInfoVo;
import com.atguigu.tingshu.vo.album.AlbumListVo;
import com.atguigu.tingshu.vo.album.AlbumStatVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "专辑管理")
@RestController
@RequestMapping("api/album")
@SuppressWarnings({"all"})
public class AlbumInfoApiController {

	@Autowired
	private AlbumInfoService albumInfoService;

	@Autowired
	private BaseCategoryService baseCategoryService;

	@GetMapping("/category/getBaseCategoryList")
	@Operation(summary = "获取专辑分类列表")
		public Result<List<JSONObject>> getBaseCategoryList() {
		List<JSONObject> baseCategoryList = albumInfoService.getBaseCategoryList();
		return Result.ok(baseCategoryList);
	}

	@GetMapping("/category/findAttribute/{category1Id}")
	@Operation(summary = "根据一级分类Id获取分类属性以及属性值（标签名，标签值）")
	public Result<List<BaseAttribute>> findAttribute(@PathVariable("category1Id") Long category1Id) {
		List<BaseAttribute> baseAttributeList = albumInfoService.findAttribute(category1Id);
		return Result.ok(baseAttributeList);
	}

	/**
	 * 新增专辑
	 * @param albumInfoVo
	 * @return
	 */
	@PostMapping("/albumInfo/saveAlbumInfo")
	@Operation(summary = "新增专辑")
	@GuiguLogin(required = true)
	public Result saveAlbumInfo(@Validated @RequestBody AlbumInfoVo albumInfoVo) {
		Long userId = AuthContextHolder.getUserId();
		albumInfoService.saveAlbumInfo(albumInfoVo,userId);
		return Result.ok();
	}

	@PostMapping("/albumInfo/findUserAlbumPage/{page}/{limit}")
	@Operation(summary = "专辑分页查询")
	@GuiguLogin(required = true)
	public Result<Page<AlbumListVo>> findUserAlbumPage(@PathVariable("page") Integer page,
													   @PathVariable("limit") Integer limit,
													   @RequestBody AlbumInfoQuery albumInfoQuery) {
		Page<AlbumListVo> albumInfoVoPage = new Page<>(page, limit);
		Long userId = AuthContextHolder.getUserId();
		albumInfoVoPage = albumInfoService.findUserAlbumPage(albumInfoVoPage,userId,albumInfoQuery);
		return Result.ok(albumInfoVoPage);
	}

	@GuiguLogin
	@DeleteMapping("/albumInfo/removeAlbumInfo/{id}")
	@Operation(summary = "根据ID删除专辑")
	public Result removeAlbumInfo(@PathVariable("id") Long id) {
		albumInfoService.removeAlbumInfo(id);
		return Result.ok();
	}

	/**
	 *   修改专辑
	 * @param id
	 * @param albumInfoVo
	 * @return
	 */
	@GuiguLogin(required = true)
	@PutMapping("/albumInfo/updateAlbumInfo/{id}")
	@Operation(summary = "修改专辑")
	public Result updateAlbumInfo(@PathVariable("id")Long id,@RequestBody AlbumInfo albumInfo) {
		albumInfoService.updateAlbumInfo(id,albumInfo);
		return Result.ok();
	}

	@GetMapping("/albumInfo/getAlbumInfo/{id}")
	@Operation(summary = "根据ID查询专辑信息")
	public Result<AlbumInfo> getAlbumInfo(@PathVariable("id") Long id) {
	   	return Result.ok(albumInfoService.getAlbumInfoFromDB(id));
	}

	/**
	 *   该接口必须登录才能访问
	 * 获取用户专辑列表
	 * @return
	 */
	@GetMapping("/albumInfo/findUserAllAlbumList")
	@Operation(summary = "获取用户专辑列表")
	@GuiguLogin(required = true)
	public Result<List<AlbumInfo>> findUserAllAlbumList() {
		//从ThreadLocal中获取当前用户id
		Long userId = AuthContextHolder.getUserId();
	    List<AlbumInfo> albumListVoList = albumInfoService.findUserAllAlbumList(userId);
		return Result.ok(albumListVoList);
	}

	/**
	 * 根据三级分类获取分类视图
	 * @param category3Id
	 * @return
	 */
  @GetMapping("/category/getCategoryView/{category3Id}")
	@Operation(summary = "根据三级分类获取分类视图")
	public Result<BaseCategoryView> getCategoryView(@PathVariable("category3Id") Long category3Id) {
		 BaseCategoryView baseCategoryView	= baseCategoryService.getCategoryView(category3Id);
		 return Result.ok(baseCategoryView);
  }

	/**
	 * 根据专辑ID获取专辑统计信息
	 * @param albumId
	 * @return
	 */
  @GetMapping("/albumInfo/getAlbumStatVo/{albumId}")
	@Operation(summary = "根据专辑ID获取专辑统计信息")
	public Result<AlbumStatVo> getAlbumStatVo(@PathVariable("albumId") Long albumId) {
	  AlbumStatVo albumStatVo = albumInfoService.getAlbumStatVo(albumId);
	  return Result.ok(albumStatVo);
  }


}

