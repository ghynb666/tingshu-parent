package com.atguigu.tingshu.album.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.atguigu.tingshu.album.mapper.BaseCategory1Mapper;
import com.atguigu.tingshu.album.mapper.BaseCategory2Mapper;
import com.atguigu.tingshu.album.mapper.BaseCategory3Mapper;
import com.atguigu.tingshu.album.mapper.BaseCategoryViewMapper;
import com.atguigu.tingshu.album.service.BaseCategoryService;
import com.atguigu.tingshu.model.album.BaseCategory1;
import com.atguigu.tingshu.model.album.BaseCategory2;
import com.atguigu.tingshu.model.album.BaseCategory3;
import com.atguigu.tingshu.model.album.BaseCategoryView;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@SuppressWarnings({"all"})
public class BaseCategoryServiceImpl extends ServiceImpl<BaseCategory1Mapper, BaseCategory1> implements BaseCategoryService {

	@Autowired
	private BaseCategory1Mapper baseCategory1Mapper;

	@Autowired
	private BaseCategory2Mapper baseCategory2Mapper;

	@Autowired
	private BaseCategory3Mapper baseCategory3Mapper;

	@Autowired
	private BaseCategoryViewMapper baseCategoryViewMapper;

	/**
	 * 根据三级分类获取分类视图
	 * @param category3Id
	 * @return
	 */
    @Override
    public BaseCategoryView getCategoryView(Long category3Id) {
		BaseCategoryView baseCategoryView = baseCategoryViewMapper.selectById(category3Id);
		return baseCategoryView;
    }
	/**
	 * 根据一级分类获取三级分类列表
	 * @param category1Id
	 * @return
	 */
    @Override
    public List<BaseCategory3> findTopBaseCategory3(Long category1Id) {
		List<BaseCategory2> baseCategory2List = baseCategory2Mapper.selectList(new LambdaQueryWrapper<BaseCategory2>()
				.eq(BaseCategory2::getCategory1Id, category1Id)
				.select(BaseCategory2::getId));
		if (CollUtil.isNotEmpty(baseCategory2List)){
			List<Long> category2Ids = baseCategory2List
					.stream()
					.map(BaseCategory2::getId)
					.collect(Collectors.toList());
			List<BaseCategory3> baseCategory3List = baseCategory3Mapper.selectList(
					new LambdaQueryWrapper<BaseCategory3>()
					.in(BaseCategory3::getCategory2Id, category2Ids)
					.select(BaseCategory3::getId, BaseCategory3::getName)
					.last("limit 7")
					.orderByAsc(BaseCategory3::getOrderNum));
			return baseCategory3List;
		}
		return null;
    }
}
