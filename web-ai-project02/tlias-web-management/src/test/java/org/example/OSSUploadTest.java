package org.example;

import lombok.extern.slf4j.Slf4j;
import org.example.utils.AliyunOSSUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;

import java.io.File;
import java.nio.file.Files;

/**
 * 把本地图片上传到 OSS 的测试
 *
 * 用法：
 *   1. 把下面 LOCAL_FILE_PATH 改成你自己图片的路径
 *   2. 确认 application.yml 里的 aliyun.oss.* 已经填了真实的 Bucket、AK
 *   3. 右键运行 uploadLocalFile() 方法
 */
@Slf4j
// 只加载 OSS 相关的 Bean（走 starter 的自动配置），不会去连数据库，所以 MySQL 没启动也能跑这个测试
@SpringBootTest(classes = OSSUploadTest.TestApp.class)
class OSSUploadTest {

    @SpringBootApplication(scanBasePackages = "org.example.utils")
    static class TestApp {
    }

    /** 要上传的本地图片路径（路径用 / 分隔，不用写 \\） */
    private static final String LOCAL_FILE_PATH = "C:/Users/Zqh/Desktop/1.png";

    /** 文件类型，跟着你的图片格式改：image/png、image/jpeg 等 */
    private static final String CONTENT_TYPE = "image/png";

    @Autowired
    private AliyunOSSUtils aliyunOSSUtils;

    @Test
    void uploadLocalFile() throws Exception {
        File file = new File(LOCAL_FILE_PATH);
        if (!file.exists()) {
            throw new IllegalStateException("文件不存在，请检查路径：" + file.getAbsolutePath());
        }

        // 把本地文件包装成"前端上传的文件"：参数名 file、原始文件名、文件类型、文件内容
        MockMultipartFile multipartFile = new MockMultipartFile(
                "file",
                file.getName(),
                CONTENT_TYPE,
                Files.readAllBytes(file.toPath())
        );

        String url = aliyunOSSUtils.upload(multipartFile);

        System.out.println("上传成功，访问地址：" + url);
        log.info("上传成功，访问地址：{}", url);
    }
}
