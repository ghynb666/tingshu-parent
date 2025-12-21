package com.atguigu.tingshu.search.service;

public interface SearchService {

    /**
     * 下架专辑
     * @param albumId
     */
    void lowerAlbum(Long albumId);

    /**
     * 上架专辑
     * @param albumId
     */
    void upperAlbum(Long albumId);
}
