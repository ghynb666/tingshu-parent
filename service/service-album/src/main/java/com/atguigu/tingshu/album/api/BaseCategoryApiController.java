package com.atguigu.tingshu.album.api;

import com.alibaba.fastjson.JSONObject;
import com.atguigu.tingshu.album.service.BaseCategoryService;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.model.album.BaseCategory1;
import com.atguigu.tingshu.model.album.BaseCategory3;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@Tag(name = "分类管理")
@RestController
@RequestMapping(value="/api/album")
@SuppressWarnings({"all"})
public class BaseCategoryApiController {

	@Autowired
	private BaseCategoryService baseCategoryService;

	@GetMapping("/category/findTopBaseCategory3/{category1Id}")
	@Operation(summary = "根据一级分类Id查询三级分类列表")
	public Result<List<BaseCategory3>> findTopBaseCategory3(@PathVariable Long category1Id) {
		List<BaseCategory3> list = baseCategoryService.findTopBaseCategory3(category1Id);
		return Result.ok(list);
	}

	@GetMapping("/category/getBaseCategoryList/{category1Id}")
	@Operation(summary = "根据一级分类Id获取全部分类信息")
	public Result<JSONObject> getBaseCategoryList(@PathVariable Long category1Id) {
		JSONObject jsonObject = baseCategoryService.getBaseCategoryList(category1Id);
		return Result.ok(jsonObject);
	}

	@GetMapping("/category/findAllCategory1")
	@Operation(summary = "查询所有一级分类列表")
	public Result<List<BaseCategory1>> findAllCategory1() {
		LambdaQueryWrapper<BaseCategory1> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.select(BaseCategory1::getId);
		List<BaseCategory1> list = baseCategoryService.list(queryWrapper);
		return Result.ok(list);
	}

}

