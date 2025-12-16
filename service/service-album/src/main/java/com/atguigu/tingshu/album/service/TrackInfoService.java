package com.atguigu.tingshu.album.service;

import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.query.album.TrackInfoQuery;
import com.atguigu.tingshu.vo.album.TrackListVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface TrackInfoService extends IService<TrackInfo> {
    /**
     * 保存声音
     * @param trackInfo
     */
    void saveTrackInfo(TrackInfo trackInfo);

    /**
     * 保存声音统计数据
     * @param trackId
     * @param statType
     * @param statNum
     */
    void saveTrackStat(Long trackId,String statType,Integer statNum);

    /**
     * 查询专辑声音分页列表
     * @param userId
     * @param trackInfoQuery
     * @param trackListVoPage
     * @return
     */
    Page<TrackListVo> findAlbumTrackPage(Long userId, TrackInfoQuery trackInfoQuery, Page<TrackListVo> trackListVoPage);

    /**
     * 修改声音信息
     * @param id
     */
    void updateTrackInfo(Long id,TrackInfo trackInfo);

    /**
     * 删除声音信息
     * @param id
     */
    void removeTrackInfo(Long id);
}
