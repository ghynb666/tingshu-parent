package com.atguigu.tingshu.album.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.util.IdUtil;
import com.atguigu.tingshu.album.config.MinioConstantProperties;
import com.atguigu.tingshu.album.service.AuditService;
import com.atguigu.tingshu.album.service.FileUploadService;
import com.atguigu.tingshu.common.execption.GuiguException;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

/**
 * ClassName:FileUploadServiceImpl
 * Package:com.atguigu.tingshu.album.service.impl
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2025/12/13 21:19
 * @Version 1.0
 */
@Service
public class FileUploadServiceImpl implements FileUploadService {
    @Autowired
    private MinioConstantProperties minioConstantProperties;

    @Autowired
    private MinioClient minioClient;

    @Autowired
    private AuditService auditService;

    /**
     * 文件上传
     * @param file
     * @return
     */
    @Override
    public String fileUpload(MultipartFile file) {
        //1.业务校验验证图片内容格式是否合法
        try {
            BufferedImage bufferedImage = ImageIO.read(file.getInputStream());
            if (bufferedImage == null) {
                throw new GuiguException(400, "文件格式有误");
            }
            //2.业务校验-验证图片大小合法
            int width = bufferedImage.getWidth();
            int height = bufferedImage.getHeight();
            if (width > 900 || height > 900) {
                throw new GuiguException(400, "文件尺寸过大！");
            }
        } catch (Exception e) {
            throw new GuiguException(400, "文件格式有误");
        }
        //对图片进行审核
        String suggestion = auditService.imageModeration(file);
        if ("block".equals(suggestion) || "review".equals(suggestion)) {
            throw new GuiguException(500,"图片审核未通过");
        }
        try {
            //获取bucket桶的名字
            String bucketName = minioConstantProperties.getBucketName();
            //设置文件上传时的文件名称
            //文件上传：文件存放规则：/日期/随机名称+文件后缀
            String folder = "/" + DateUtil.today();
            //文件随机字段
            String fileName = UUID.randomUUID().toString();
            //文件后缀
            String extName = FileNameUtil.extName(file.getOriginalFilename());
            String objectName =  folder + "/" + fileName + "." + extName;

            //上传文件至minio
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(file.getInputStream(),file.getSize(),-1)
                            .contentType(file.getContentType())
                            .build()
            );
            //返回上传至minio的路径
            return minioConstantProperties.getEndpointUrl() + "/" + bucketName  + objectName;
        } catch (Exception e) {
            throw new GuiguException(500,"文件上传失败");
        }

    }
}
