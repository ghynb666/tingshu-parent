package com.atguigu.tingshu.album.service;

import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.query.album.TrackInfoQuery;
import com.atguigu.tingshu.vo.album.AlbumTrackListVo;
import com.atguigu.tingshu.vo.album.TrackListVo;
import com.atguigu.tingshu.vo.album.TrackStatMqVo;
import com.atguigu.tingshu.vo.album.TrackStatVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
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
     * 查询当前用户专辑声音分页列表
     * @param userId
     * @param trackInfoQuery
     * @param trackListVoPage
     * @return
     */
    Page<TrackListVo> findUserTrackPage(Long userId, TrackInfoQuery trackInfoQuery, Page<TrackListVo> trackListVoPage);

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

    /**
     *
     * @param userId
     * @param albumId
     * @param albumTrackListVoPage
     * @return
     */
    Page<AlbumTrackListVo> findAlbumTrackPage(Long userId, Long albumId, Page<AlbumTrackListVo> albumTrackListVoPage);

    /**
     * 更新声音统计数值
     *  注意：如果声音被播放，被评论 所属专辑也需要更新统计数值
     * @param trackStatMqVo
     */
    void updateStat(TrackStatMqVo trackStatMqVo);

    /**
     * 获取声音统计信息
     * @param trackId
     * @return
     */
    TrackStatVo getTrackStatVo(Long trackId);

    /**
     * 基于当前选择购买起始声音得到分集购买列表
     * @param trackId
     * @param userId
     * @return
     */
    List<Map<String, Object>> findUserTrackPaidList(Long trackId, Long userId);

    /**
     * 根据声音ID+声音数量获取下单付费声音列表
     * @param userId
     * @param trackId
     * @param trackCount
     * @return
     */
    List<TrackInfo> findPaidTrackInfoList(Long userId, Long trackId, Integer trackCount);
}
