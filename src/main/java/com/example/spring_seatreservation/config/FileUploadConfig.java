package com.example.spring_seatreservation.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * 文件上传配置类
 */
@Configuration
public class FileUploadConfig implements WebMvcConfigurer {

    @Value("${file.upload.path:./uploads}")
    private String uploadPath;

    @Value("${file.upload.access-path:/uploads/**}")
    private String accessPath;

    @Value("${file.upload.access-url:http://localhost:9003/uploads/}")
    private String accessUrl;

    /**
     * 配置静态资源访问
     * 将文件访问路径映射到实际的文件存储路径
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 将相对路径转换为绝对路径
        File uploadDir = new File(uploadPath);
        if (!uploadDir.isAbsolute()) {
            String userDir = System.getProperty("user.dir");
            uploadDir = new File(userDir, uploadPath);
        }
        
        // 确保上传目录存在
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdirs();
            if (!created) {
                throw new RuntimeException("无法创建上传目录: " + uploadDir.getAbsolutePath());
            }
        }

        // 配置静态资源映射
        // 访问 /uploads/** 时，实际访问的是 file.upload.path 目录下的文件
        // 注意：路径必须以 / 结尾，且使用 / 作为分隔符（即使是Windows）
        String actualPath = "file:" + uploadDir.getAbsolutePath().replace("\\", "/") + "/";
        registry.addResourceHandler(accessPath)
                .addResourceLocations(actualPath);
    }

    public String getUploadPath() {
        return uploadPath;
    }

    public String getAccessPath() {
        return accessPath;
    }

    public String getAccessUrl() {
        return accessUrl;
    }
}











