package com.atguigu.tingshu.album.service;

import com.atguigu.tingshu.model.album.TrackInfo;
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


}
