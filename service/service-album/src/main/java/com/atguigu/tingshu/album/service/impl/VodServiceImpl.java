package com.atguigu.tingshu.album.service.impl;

import com.atguigu.tingshu.album.config.VodConstantProperties;
import com.atguigu.tingshu.album.service.VodService;
import com.atguigu.tingshu.common.execption.GuiguException;
import com.atguigu.tingshu.common.util.UploadFileUtil;
import com.atguigu.tingshu.vo.album.TrackMediaInfoVo;
import com.qcloud.vod.VodUploadClient;
import com.qcloud.vod.model.VodUploadRequest;
import com.qcloud.vod.model.VodUploadResponse;
import com.tencentcloudapi.common.AbstractModel;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.vod.v20180717.VodClient;
import com.tencentcloudapi.vod.v20180717.models.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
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

    /**
     * TODO 根据上传至云点播平台的
     * @param mediaFileId
     * @return
     */
    @Override
    public TrackMediaInfoVo getTrackMediaInfoVo(String mediaFileId) {
        try{
            // 密钥信息从环境变量读取，需要提前在环境变量中设置 TENCENTCLOUD_SECRET_ID 和 TENCENTCLOUD_SECRET_KEY
            // 使用环境变量方式可以避免密钥硬编码在代码中，提高安全性
            // 生产环境建议使用更安全的密钥管理方案，如密钥管理系统(KMS)、容器密钥注入等
            // 请参见：https://cloud.tencent.com/document/product/1278/85305
            // 密钥可前往官网控制台 https://console.cloud.tencent.com/cam/capi 进行获取
            Credential cred = new Credential(vodConstantProperties.getSecretId(), vodConstantProperties.getSecretKey());
            // 使用临时密钥示例
            // Credential cred = new Credential("SecretId", "SecretKey", "Token");
            // 实例化要请求产品的client对象,clientProfile是可选的
            VodClient client = new VodClient(cred, vodConstantProperties.getRegion());
            // 实例化一个请求对象,每个接口都会对应一个request对象
            DescribeMediaInfosRequest req = new DescribeMediaInfosRequest();
            String[] fileIds1 = {mediaFileId};
            req.setFileIds(fileIds1);

            // 返回的resp是一个DescribeMediaInfosResponse的实例，与请求对象对应
            DescribeMediaInfosResponse resp = client.DescribeMediaInfos(req);
            // 输出json格式的字符串回包
//            System.out.println(AbstractModel.toJsonString(resp));
            if (resp != null) {
                MediaInfo[] mediaInfoSet = resp.getMediaInfoSet();
                if (mediaInfoSet != null && mediaInfoSet.length > 0) {
                    MediaInfo mediaInfo = mediaInfoSet[0];
                    //获取基本数据
                    MediaBasicInfo basicInfo = mediaInfo.getBasicInfo();
                    //获取元数据
                    MediaMetaData metaData = mediaInfo.getMetaData();
                    TrackMediaInfoVo trackMediaInfoVo = new TrackMediaInfoVo();
                    trackMediaInfoVo.setMediaUrl(basicInfo.getMediaUrl());
                    trackMediaInfoVo.setSize(metaData.getSize());
                    trackMediaInfoVo.setType(basicInfo.getType());
                    trackMediaInfoVo.setDuration(metaData.getDuration());
                    return trackMediaInfoVo;
                }
            }
        } catch (TencentCloudSDKException e) {
            throw new GuiguException(500,"获取点播平台音频详情信息失败");
        }
        return null;
    }

    /**
     * 删除声音
     * @param mediaFileId
     */
    @Override
    public void deleteMedia(String mediaFileId) {
        try{
            // 密钥信息从环境变量读取，需要提前在环境变量中设置 TENCENTCLOUD_SECRET_ID 和 TENCENTCLOUD_SECRET_KEY
            // 使用环境变量方式可以避免密钥硬编码在代码中，提高安全性
            // 生产环境建议使用更安全的密钥管理方案，如密钥管理系统(KMS)、容器密钥注入等
            // 请参见：https://cloud.tencent.com/document/product/1278/85305
            // 密钥可前往官网控制台 https://console.cloud.tencent.com/cam/capi 进行获取
            Credential cred = new Credential(vodConstantProperties.getSecretId(), vodConstantProperties.getSecretKey());

            // 实例化要请求产品的client对象,clientProfile是可选的
            VodClient client = new VodClient(cred, vodConstantProperties.getRegion());
            // 实例化一个请求对象,每个接口都会对应一个request对象
            DeleteMediaRequest req = new DeleteMediaRequest();

            // 返回的resp是一个DeleteMediaResponse的实例，与请求对象对应
            client.DeleteMedia(req);

        } catch (TencentCloudSDKException e) {
            log.error("[专辑服务]删除点播平台文件异常：{}", e);
            throw new GuiguException(500,"删除媒体中的视频失败");
        }
    }
}
