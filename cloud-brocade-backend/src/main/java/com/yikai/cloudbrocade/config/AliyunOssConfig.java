package com.yikai.cloudbrocade.config;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
public class AliyunOssConfig {

    @Value("${aliyun.oss.endpoint:oss-cn-hangzhou.aliyuncs.com}")
    private String endpoint;

    @Value("${aliyun.oss.bucketName:yunjinwenhua-wechat}")
    private String bucketName;

    @Value("${aliyun.oss.accessKeyId:#{null}}")
    private String accessKeyId;

    @Value("${aliyun.oss.accessKeySecret:#{null}}")
    private String accessKeySecret;

    @Bean
    public OSS ossClient() {
        // 从环境变量读取（优先）
        String envAccessKeyId = System.getenv("OSS_ACCESS_KEY_ID");
        String envAccessKeySecret = System.getenv("OSS_ACCESS_KEY_SECRET");

        String finalAccessKeyId = (envAccessKeyId != null && !envAccessKeyId.isEmpty())
                ? envAccessKeyId : accessKeyId;
        String finalAccessKeySecret = (envAccessKeySecret != null && !envAccessKeySecret.isEmpty())
                ? envAccessKeySecret : accessKeySecret;

        if (finalAccessKeyId == null || finalAccessKeySecret == null) {
            throw new RuntimeException("阿里云OSS AccessKey未配置，请设置环境变量或配置文件");
        }

        return new OSSClientBuilder().build(endpoint, finalAccessKeyId, finalAccessKeySecret);
    }
}