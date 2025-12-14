package com.atguigu.tingshu.album.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * ClassName:FileUploadService
 * Package:com.atguigu.tingshu.album.service
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2025/12/13 21:19
 * @Version 1.0
 */
public interface FileUploadService {
    /**
     * 文件上传
     * @param file
     * @return
     */
    String fileUpload(MultipartFile file);
}
