package com.atguigu.tingshu.album.service;

import com.atguigu.tingshu.vo.album.TrackInfoVo;
import com.atguigu.tingshu.vo.album.TrackMediaInfoVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface VodService {
    /**
     * 云点播文件上传
     * @param file
     * @return
     */
    Map<String, String> uploadTrack(MultipartFile file);

    TrackMediaInfoVo getTrackMediaInfoVo(String mediaFileId);

    /**
     * 删除声音
     * @param mediaFileId
     */
    void deleteMedia(String mediaFileId);
}
