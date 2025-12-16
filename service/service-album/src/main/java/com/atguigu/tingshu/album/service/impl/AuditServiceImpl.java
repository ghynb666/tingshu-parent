package com.atguigu.tingshu.album.service.impl;

import com.atguigu.tingshu.album.config.VodConstantProperties;
import com.atguigu.tingshu.album.service.AuditService;
import com.atguigu.tingshu.common.execption.GuiguException;

import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.ims.v20201229.ImsClient;
import com.tencentcloudapi.ims.v20201229.models.ImageModerationRequest;
import com.tencentcloudapi.ims.v20201229.models.ImageModerationResponse;
import com.tencentcloudapi.tms.v20201229.TmsClient;
import com.tencentcloudapi.tms.v20201229.models.TextModerationRequest;
import com.tencentcloudapi.tms.v20201229.models.TextModerationResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;

/**
 * ClassName:AuditServiceImpl
 * Package:com.atguigu.tingshu.album.service.impl
 * Description:
 *
 * @Author 郭浩宇
 * @Create 2025/12/16 15:14
 * @Version 1.0
 */
@Service
public class AuditServiceImpl implements AuditService {

    @Autowired
    private VodConstantProperties vodConstantProperties;
    /**
     * 文本审核
     * @param content
     * @return
     */
    @Override
    public String textModeration(String content) {
        try{
            // 1. 将字符串转为字节数组（使用 UTF-8 编码）
            byte[] stringBytes = content.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            // 2. 进行 Base64 编码
            String encodedString = Base64.getEncoder().encodeToString(stringBytes);
            Credential cred = new Credential(vodConstantProperties.getSecretId(), vodConstantProperties.getSecretKey());

            // 实例化要请求产品的client对象,clientProfile是可选的
            TmsClient client = new TmsClient(cred, vodConstantProperties.getRegion());
            // 实例化一个请求对象,每个接口都会对应一个request对象
            TextModerationRequest req = new TextModerationRequest();
            req.setContent(encodedString);
            // 返回的resp是一个TextModerationResponse的实例，与请求对象对应
            TextModerationResponse resp = client.TextModeration(req);
            //返回审核建议
            if (resp != null){
                String suggestion = resp.getSuggestion();
                return suggestion.toLowerCase();
            }
        } catch (TencentCloudSDKException e) {
           throw new GuiguException(500,"文本安全审核服务调用失败" + e.getMessage());
        }
        return null;
    }

    /**
     * 图片审核
     * @param fileContent
     * @return
     */
    @Override
    public String imageModeration(MultipartFile fileContent) {
        try{

            Credential cred = new Credential(vodConstantProperties.getSecretId(), vodConstantProperties.getSecretKey());
            // 实例化要请求产品的client对象,clientProfile是可选的
            ImsClient client = new ImsClient(cred, vodConstantProperties.getRegion());
            // 实例化一个请求对象,每个接口都会对应一个request对象
            ImageModerationRequest req = new ImageModerationRequest();
            req.setFileContent(Base64.getEncoder().encodeToString(fileContent.getBytes()));
            // 返回的resp是一个ImageModerationResponse的实例，与请求对象对应
            ImageModerationResponse resp = client.ImageModeration(req);
            // 输出json格式的字符串回包
            if (resp != null){
                String suggestion = resp.getSuggestion();
                return suggestion.toLowerCase();
            }
        } catch (Exception e) {
            throw new GuiguException(500,"图片审核服务存在异常" + e.getMessage());
        }
        return null;
    }
}
