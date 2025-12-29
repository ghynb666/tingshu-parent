package com.atguigu.tingshu.album.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.atguigu.tingshu.album.mapper.BaseCategory1Mapper;
import com.atguigu.tingshu.album.mapper.BaseCategory2Mapper;
import com.atguigu.tingshu.album.mapper.BaseCategory3Mapper;
import com.atguigu.tingshu.album.mapper.BaseCategoryViewMapper;
import com.atguigu.tingshu.album.service.BaseCategoryService;
import com.atguigu.tingshu.common.annotation.GuiguCache;
import com.atguigu.tingshu.common.aspect.GuiguCacheAspect;
import com.atguigu.tingshu.model.album.BaseCategory1;
import com.atguigu.tingshu.model.album.BaseCategory2;
import com.atguigu.tingshu.model.album.BaseCategory3;
import com.atguigu.tingshu.model.album.BaseCategoryView;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
    @Autowired
    private GuiguCacheAspect guiguCacheAspect;

	/**
	 * 根据三级分类获取分类视图
	 * @param category3Id
	 * @return
	 */
    @Override
	@GuiguCache(prefix = "category:categoryview:")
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
	@GuiguCache(prefix = "category:topcategory3:")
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

	/**
	 * 根据一级分类Id获取全部分类信息
	 * @param category1Id
	 * @return
	 */
	@Override
	@GuiguCache(prefix = "category:categoryby1Id:")
	public JSONObject getBaseCategoryList(Long category1Id) {
		//现根据一级分类Id获取所有分类
		List<BaseCategoryView> baseCategoryViews = baseCategoryViewMapper.selectList(new LambdaQueryWrapper<BaseCategoryView>()
				.eq(BaseCategoryView::getCategory1Id, category1Id));

		//构建一级分类对应的JSON对象
		JSONObject jsonObject1 = new JSONObject();
		jsonObject1.put("categoryId", category1Id);
		jsonObject1.put("categoryName", baseCategoryViews.get(0).getCategory1Name());

		//处理二级分类，对当前一级分类根据二级分类ID进行分组
		Map<Long, List<BaseCategoryView>> map2 = baseCategoryViews.stream()
				.collect(Collectors.groupingBy(BaseCategoryView::getCategory2Id));
		//新建一个list集合用于保存二级分类
		List<JSONObject> list2 = new ArrayList<>();
		//遍历二级分类分组结果，构建JSON对象标识每个二级分类及其子类
		for (Map.Entry<Long, List<BaseCategoryView>> entry2 : map2.entrySet()) {
			JSONObject jsonObject2 = new JSONObject();
			Long categoryId2 = entry2.getKey();
			jsonObject2.put("categoryId", categoryId2);
			jsonObject2.put("categoryName", entry2.getValue().get(0).getCategory2Name());


			//处理三级分类，
			//新建三级分类的集合
			List<JSONObject> list3 = new ArrayList<>();
			for (BaseCategoryView baseCategoryView : entry2.getValue()) {
				JSONObject jsonObject3 = new JSONObject();
				jsonObject3.put("categoryId", baseCategoryView.getCategory3Id());
				jsonObject3.put("categoryName", baseCategoryView.getCategory3Name());
				list3.add(jsonObject3);
			}
			jsonObject2.put("categoryChild", list3);
			list2.add(jsonObject2);
		}
		jsonObject1.put("categoryChild", list2);
		return jsonObject1;
	}

}
