package com.atguigu.tingshu.search.service;

import java.util.Map;

public interface ItemService {

    /**
     * 专辑详情页面渲染所需要数据
     * @param albumId
     * @return
     */
    Map<String, Object> getItemData(Long albumId);
}
