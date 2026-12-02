package com.aliyun.oss;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;


@Data
@ConfigurationProperties(prefix = "aliyun.oss")
public class AliyunOSSProperties {

    /** 访问域名，例如 https://oss-cn-beijing.aliyuncs.com */
    private String endpoint;

    /** 地域，例如 cn-beijing */
    private String region;

    /** Bucket 名称 */
    private String bucketName;

    /** RAM 用户的 AccessKey ID */
    private String accessKeyId;

    /** RAM 用户的 AccessKey Secret */
    private String accessKeySecret;
}
