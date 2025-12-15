package com.atguigu.tingshu.album.service.impl;

import com.atguigu.tingshu.album.config.VodConstantProperties;
import com.atguigu.tingshu.album.service.VodService;
import com.atguigu.tingshu.common.execption.GuiguException;
import com.atguigu.tingshu.common.util.UploadFileUtil;
import com.qcloud.vod.VodUploadClient;
import com.qcloud.vod.model.VodUploadRequest;
import com.qcloud.vod.model.VodUploadResponse;
import com.tencentcloudapi.vod.v20180717.VodClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;


@Service
@Slf4j
public class VodServiceImpl implements VodService {

    @Autowired
    private VodConstantProperties vodConstantProperties;

    @Autowired
    private VodUploadClient vodUploadClient;

    /**
     * 云点播文件上传
     * @param file
     * @return
     */
    @Override
    public Map<String, String> uploadTrack(MultipartFile file) {
        //将要上传的本地文件先上传至临时缓冲区
        String tempPath = UploadFileUtil.uploadTempPath(vodConstantProperties.getTempPath(), file);
        //构造上传请求对象
        VodUploadRequest vodUploadRequest = new VodUploadRequest();
        vodUploadRequest.setMediaFilePath(tempPath);

        //调用上传
        try {
            Map<String,String> mediaMap = new HashMap<>();
            VodUploadResponse vodUploadResponse = vodUploadClient.upload(vodConstantProperties.getRegion(), vodUploadRequest);
            if (vodUploadResponse != null) {
                mediaMap.put("mediaFileId",vodUploadResponse.getFileId());
                mediaMap.put("mediaUrl",vodUploadResponse.getMediaUrl());
                return mediaMap;
            }
            return Map.of();
        } catch (Exception e) {
           throw new GuiguException(500,"上传云点播服务失败" + e);
        }
    }
}
