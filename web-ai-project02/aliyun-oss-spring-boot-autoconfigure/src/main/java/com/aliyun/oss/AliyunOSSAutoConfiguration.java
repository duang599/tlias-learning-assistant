package com.aliyun.oss;

import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.credentials.StaticCredentialsProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;


@AutoConfiguration
@EnableConfigurationProperties(AliyunOSSProperties.class)
@ConditionalOnProperty(prefix = "aliyun.oss", name = "access-key-id")
public class AliyunOSSAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public OSSClient ossClient(AliyunOSSProperties properties) {
        return OSSClient.newBuilder()
                .credentialsProvider(new StaticCredentialsProvider(
                        properties.getAccessKeyId(), properties.getAccessKeySecret()))
                .region(properties.getRegion())
                .endpoint(properties.getEndpoint())
                .build();
    }
}
