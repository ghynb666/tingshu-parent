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
}
