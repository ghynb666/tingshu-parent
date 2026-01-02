package com.atguigu.tingshu.album.impl;


import com.atguigu.tingshu.album.AlbumFeignClient;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.model.album.*;
import com.atguigu.tingshu.vo.album.AlbumStatVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class AlbumDegradeFeignClient implements AlbumFeignClient {


    @Override
    public Result<AlbumInfo> getAlbumInfo(Long id) {
        log.error("远程调用专辑服务获取详情信息失败");
        return null;
    }

    /**
     * 根据三级分类获取分类视图
     * @param category3Id
     * @return
     */
    @Override
    public Result<BaseCategoryView> getCategoryView(Long category3Id) {
        log.info("远程调用根据三级分类获取分类视图失败");
        return null;
    }

    /**
     * 根据一级分类Id查询三级分类列表
     * @param category1Id
     * @return
     */
    @Override
    public Result<List<BaseCategory3>> findTopBaseCategory3(Long category1Id) {
        log.error("远程调用根据一级分类Id查询三级分类列表失败");
        return null;
    }

    /**
     * 根据专辑ID获取专辑统计信息
     * @param albumId
     * @return
     */
    @Override
    public Result<AlbumStatVo> getAlbumStatVo(Long albumId) {
        log.error("远程调用根据专辑ID获取专辑统计信息失败");
        return null;
    }

    /**
     * 获取所有一级分类
     * @return
     */
    @Override
    public Result<List<BaseCategory1>> findAllCategory1() {
        log.error("远程调用获取所有一级分类失败");
        return null;
    }

    /**
     * 根据声音ID+声音数量获取下单付费声音列表
     * @param trackId
     * @param trackCount
     * @return
     */
    @Override
    public Result<List<TrackInfo>> findPaidTrackInfoList(Long trackId, Integer trackCount) {
        log.error("根据声音ID+声音数量获取下单付费声音列表失败");
        return null;
    }

    /**
     * 获取声音信息
     * @param id
     * @return
     */
    @Override
    public Result<TrackInfo> getTrackInfo(Long id) {
        return null;
    }
}
