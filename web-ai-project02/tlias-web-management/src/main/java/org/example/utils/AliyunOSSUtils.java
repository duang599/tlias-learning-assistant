package org.example.utils;

import com.aliyun.oss.AliyunOSSProperties;
import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.models.PutObjectRequest;
import com.aliyun.sdk.service.oss2.transport.BinaryData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class AliyunOSSUtils {

    private final OSSClient ossClient;
    private final AliyunOSSProperties properties;

    /**
     * 把文件上传到 OSS，返回可以直接访问的 URL
     *
     * @param file 前端上传的文件
     * @return 形如 https://bucket.oss-cn-hangzhou.aliyuncs.com/2026/10/08/xxx.png
     */
    public String upload(MultipartFile file) throws IOException {
        String objectName = buildObjectName(file.getOriginalFilename());
        String contentType = file.getContentType() == null
                ? "application/octet-stream" : file.getContentType();

        // V2 用 PutObjectRequest 描述一次上传，文件内容放在 body 里
        PutObjectRequest request = PutObjectRequest.newBuilder()
                .bucket(properties.getBucketName())
                .key(objectName)
                .contentType(contentType)
                .body(BinaryData.fromStream(file.getInputStream(), file.getSize()))
                .build();

        ossClient.putObject(request);
        return buildUrl(objectName);
    }

    /**
     * 生成 OSS 上的对象名：按日期分目录 + UUID 文件名，避免同名覆盖
     */
    private String buildObjectName(String originalFilename) {
        String extension = "";
        if (originalFilename != null) {
            int dot = originalFilename.lastIndexOf('.');
            if (dot > -1) {
                extension = originalFilename.substring(dot);
            }
        }
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        String fileName = UUID.randomUUID().toString().replace("-", "");
        return date + "/" + fileName + extension;
    }

    /**
     * 拼接访问地址。前提是 Bucket 的读写权限不是"私有"，
     * 否则浏览器打开这个 URL 会报 AccessDenied。
     */
    private String buildUrl(String objectName) {
        String host = properties.getEndpoint().replaceFirst("^https?://", "");
        return "https://" + properties.getBucketName() + "." + host + "/" + objectName;
    }
}
