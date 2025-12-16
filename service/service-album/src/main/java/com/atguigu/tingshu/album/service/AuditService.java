package com.atguigu.tingshu.album.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * ClassName:AuditService
 * Package:com.atguigu.tingshu.album.service
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2025/12/16 15:13
 * @Version 1.0
 */
public interface AuditService {

    /**
     * 文本审核
     */
    String textModeration(String content);

    /**
     * 图片审核
     * @param fileContent
     * @return
     */
    String imageModeration(MultipartFile fileContent);

    /**
     * 根据云点播返回的音频的唯一id来发起审核音频的任务
     */
    String enableMediaModeration(String mediaFileId);

    /**
     * 查询音频审核结果
     */
    String getMediaModerationResult(String mediaFileId);
}
