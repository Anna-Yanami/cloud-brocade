package com.yikai.cloudbrocade.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

public interface OssService {
    /**
     * 上传文件到OSS
     * @param file 文件
     * @param dir 目录
     * @return 文件访问URL
     */
    String uploadFile(MultipartFile file, String dir);

    /**
     * 上传文件流到OSS
     * @param inputStream 文件流
     * @param fileName 文件名
     * @param dir 目录
     * @return 文件访问URL
     */
    String uploadInputStream(InputStream inputStream, String fileName, String dir);

    /**
     * 删除文件
     * @param fileUrl 文件URL
     */
    void deleteFile(String fileUrl);

    /**
     * 获取文件访问URL
     * @param objectName OSS对象名
     * @return URL
     */
    String getFileUrl(String objectName);
}