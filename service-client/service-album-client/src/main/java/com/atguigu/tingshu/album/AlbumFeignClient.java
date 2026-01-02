package com.atguigu.tingshu.album;

import com.atguigu.tingshu.album.impl.AlbumDegradeFeignClient;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.model.album.*;
import com.atguigu.tingshu.vo.album.AlbumStatVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * <p>
 * 专辑模块远程调用Feign接口
 * </p>
 *
 * @author atguigu
 */
@FeignClient(value = "service-album",path = "api/album", fallback = AlbumDegradeFeignClient.class)
public interface AlbumFeignClient {
    @GetMapping("/albumInfo/getAlbumInfo/{id}")
    Result<AlbumInfo> getAlbumInfo(@PathVariable("id") Long id);

    @GetMapping("/category/getCategoryView/{category3Id}")
    Result<BaseCategoryView> getCategoryView(@PathVariable("category3Id") Long category3Id);

    @GetMapping("/category/findTopBaseCategory3/{category1Id}")
    Result<List<BaseCategory3>> findTopBaseCategory3(@PathVariable Long category1Id);

    @GetMapping("/albumInfo/getAlbumStatVo/{albumId}")
    Result<AlbumStatVo> getAlbumStatVo(@PathVariable("albumId") Long albumId);

    @GetMapping("/category/findAllCategory1")
    Result<List<BaseCategory1>> findAllCategory1();

    @GetMapping("/trackInfo/findPaidTrackInfoList/{trackId}/{trackCount}")
    Result<List<TrackInfo>> findPaidTrackInfoList(@PathVariable("trackId")Long trackId,
                                                         @PathVariable("trackCount")Integer trackCount);

    @GetMapping("/trackInfo/getTrackInfo/{id}")
    Result<TrackInfo> getTrackInfo(@PathVariable Long id);
}
