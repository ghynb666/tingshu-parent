package com.atguigu.tingshu.album.service;

import com.atguigu.tingshu.model.album.BaseCategory1;
import com.atguigu.tingshu.model.album.BaseCategoryView;
import com.baomidou.mybatisplus.extension.service.IService;

public interface BaseCategoryService extends IService<BaseCategory1> {

    /**
     * 根据三级分类获取分类视图
     * @param category3Id
     * @return
     */
    BaseCategoryView getCategoryView(Long category3Id);
}
