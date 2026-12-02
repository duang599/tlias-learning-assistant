package org.example;

import com.aliyun.oss.AliyunOSSProperties;
import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.models.DeleteObjectRequest;
import org.example.utils.AliyunOSSUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.mock.web.MockMultipartFile;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 自定义 starter 的冒烟测试：
 * 1. autoconfigure 的 imports 文件是否正确写进了依赖 jar
 * 2. 业务侧只引 starter（没有任何本地配置类）时，容器里能不能拿到 OSSClient 和绑定好的配置
 * 3. 端到端真的往 OSS 传一个文件，再删掉
 * <p>
 * 只扫描 org.example.utils，避免牵动 controller/service/mapper，数据库没启动也能跑。
 */
@SpringBootTest(classes = OssStarterSmokeTest.TestApp.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE)
class OssStarterSmokeTest {

    @SpringBootApplication(scanBasePackages = "org.example.utils")
    static class TestApp {
    }

    @Autowired
    private ApplicationContext context;

    @Autowired
    private AliyunOSSUtils aliyunOSSUtils;

    @Value("${aliyun.oss.endpoint}")
    private String expectedEndpoint;

    @Value("${aliyun.oss.region}")
    private String expectedRegion;

    @Value("${aliyun.oss.bucket-name}")
    private String expectedBucket;

    @Test
    void importsFileRegistersAutoConfiguration() throws Exception {
        String resource = "META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports";
        Enumeration<URL> urls = getClass().getClassLoader().getResources(resource);
        assertThat(urls.hasMoreElements())
                .as("classpath 上找不到 " + resource + "，说明 autoconfigure 的 jar 里没带自动配置声明")
                .isTrue();

        List<String> candidates = new ArrayList<>();
        while (urls.hasMoreElements()) {
            try (InputStream in = urls.nextElement().openStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                reader.lines()
                        .map(String::trim)
                        .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                        .forEach(candidates::add);
            }
        }
        assertThat(candidates).contains("com.aliyun.oss.AliyunOSSAutoConfiguration");
    }

    @Test
    void contextProvidesOssClientAndBoundProperties() {
        OSSClient client = context.getBean(OSSClient.class);
        assertThat(client).as("自动配置应该把 OSSClient 注册到容器里").isNotNull();

        AliyunOSSProperties properties = context.getBean(AliyunOSSProperties.class);
        assertThat(properties.getEndpoint()).isEqualTo(expectedEndpoint);
        assertThat(properties.getRegion()).isEqualTo(expectedRegion);
        assertThat(properties.getBucketName()).isEqualTo(expectedBucket);
        assertThat(properties.getAccessKeyId()).isNotBlank();
        assertThat(properties.getAccessKeySecret()).isNotBlank();

        assertThat(aliyunOSSUtils).as("AliyunOSSUtils 应该能注入 OSSClient 和配置").isNotNull();
    }

    @Test
    void uploadRealFileAndDeleteIt() throws Exception {
        byte[] content = "hello from aliyun-oss-spring-boot-starter".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile(
                "file", "starter-smoke-test.txt", "text/plain", content);

        String url = aliyunOSSUtils.upload(file);
        System.out.println("==> 上传成功，访问地址：" + url);
        assertThat(url).startsWith("https://").contains(expectedBucket);

        // 验证完就删掉，别在你的 bucket 里留垃圾
        String objectKey = url.substring(url.indexOf(".com/") + ".com/".length());
        context.getBean(OSSClient.class).deleteObject(
                DeleteObjectRequest.newBuilder().bucket(expectedBucket).key(objectKey).build());
        System.out.println("==> 已清理测试对象：" + objectKey);
    }
}
