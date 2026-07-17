package com.yikai.cloudbrocade.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.PutObjectResult;
import com.yikai.cloudbrocade.config.AliyunOssConfig;
import com.yikai.cloudbrocade.service.OssService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Slf4j
@Service
public class OssServiceImpl implements OssService {

    @Autowired
    private OSS ossClient;

    @Autowired
    private AliyunOssConfig ossConfig;

    @Override
    public String uploadFile(MultipartFile file, String dir) {
        try {
            String originalFilename = file.getOriginalFilename();
            String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;
            String objectName = dir + "/" + fileName;

            PutObjectResult result = ossClient.putObject(ossConfig.getBucketName(), objectName, file.getInputStream());
            log.info("文件上传成功: {}", objectName);

            return getFileUrl(objectName);
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }

    @Override
    public String uploadInputStream(InputStream inputStream, String fileName, String dir) {
        String objectName = dir + "/" + fileName;
        ossClient.putObject(ossConfig.getBucketName(), objectName, inputStream);
        log.info("文件流上传成功: {}", objectName);
        return getFileUrl(objectName);
    }

    @Override
    public void deleteFile(String fileUrl) {
        // 从URL中提取objectName
        String objectName = extractObjectNameFromUrl(fileUrl);
        if (objectName != null) {
            ossClient.deleteObject(ossConfig.getBucketName(), objectName);
            log.info("文件删除成功: {}", objectName);
        }
    }

    @Override
    public String getFileUrl(String objectName) {
        // 生成外网访问URL
        return "https://" + ossConfig.getBucketName() + "." + ossConfig.getEndpoint() + "/" + objectName;
    }

    private String extractObjectNameFromUrl(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return null;
        }
        String prefix = "https://" + ossConfig.getBucketName() + "." + ossConfig.getEndpoint() + "/";
        if (fileUrl.startsWith(prefix)) {
            return fileUrl.substring(prefix.length());
        }
        return null;
    }
}