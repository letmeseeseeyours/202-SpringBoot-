package com.example.studyroom.service.impl;

import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.config.FileUploadConfig;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.studyroom.service.FileUploadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 文件上传服务实现类
 */
@Service
public class FileUploadServiceImpl implements FileUploadService {

    private static final Logger logger = LoggerFactory.getLogger(FileUploadServiceImpl.class);

    @Autowired
    private FileUploadConfig fileUploadConfig;

    @Value("${file.upload.allowed-types:jpg,jpeg,png,gif,bmp,webp}")
    private String allowedTypes;

    @Value("${file.upload.max-size:10485760}")
    private Long maxSize;

    @Override
    public R uploadFile(MultipartFile file, String folder) {
        // 验证文件
        validateFile(file);

        try {
            // 生成文件存储路径
            String filePath = generateFilePath(file, folder);

            // 保存文件
            File targetFile = new File(filePath);
            File parentDir = targetFile.getParentFile();
            if (!parentDir.exists()) {
                boolean created = parentDir.mkdirs();
                if (!created) {
                    logger.error("创建目录失败：{}", parentDir.getAbsolutePath());
                    throw new BusinessException(500, "创建上传目录失败，请检查权限");
                }
            }
            file.transferTo(targetFile);

            // 生成访问URL
            String fileUrl = generateFileUrl(filePath);

            logger.info("文件上传成功：{} -> {}", file.getOriginalFilename(), fileUrl);
            return R.ok()
                    .msg("文件上传成功")
                    .data("url", fileUrl)
                    .data("fileName", file.getOriginalFilename())
                    .data("fileSize", file.getSize());

        } catch (IOException e) {
            logger.error("文件上传失败：{}", file.getOriginalFilename(), e);
            throw new BusinessException(500, "文件上传失败：" + e.getMessage());
        }
    }

    @Override
    public R uploadFiles(MultipartFile[] files, String folder) {
        if (files == null || files.length == 0) {
            throw new BusinessException(400, "文件不能为空");
        }

        List<String> urls = new ArrayList<>();
        List<String> failedFiles = new ArrayList<>();

        for (MultipartFile file : files) {
            try {
                validateFile(file);
                String filePath = generateFilePath(file, folder);

                File targetFile = new File(filePath);
                File parentDir = targetFile.getParentFile();
                if (!parentDir.exists()) {
                    parentDir.mkdirs();
                }
                file.transferTo(targetFile);

                String fileUrl = generateFileUrl(filePath);
                urls.add(fileUrl);

            } catch (Exception e) {
                logger.error("文件上传失败：{}", file.getOriginalFilename(), e);
                failedFiles.add(file.getOriginalFilename());
            }
        }

        if (urls.isEmpty()) {
            throw new BusinessException(500, "所有文件上传失败");
        }

        String message = String.format("成功上传 %d 个文件", urls.size());
        if (!failedFiles.isEmpty()) {
            message += String.format("，失败 %d 个：%s", failedFiles.size(), String.join(", ", failedFiles));
        }

        return R.ok()
                .msg(message)
                .data("urls", urls)
                .data("successCount", urls.size())
                .data("failedCount", failedFiles.size())
                .data("failedFiles", failedFiles);
    }

    @Override
    public R deleteFile(String fileUrl) {
        if (!StringUtils.hasText(fileUrl)) {
            throw new BusinessException(400, "文件URL不能为空");
        }

        try {
            // 从URL中提取文件路径
            String filePath = extractFilePathFromUrl(fileUrl);
            File file = new File(filePath);

            if (file.exists() && file.isFile()) {
                boolean deleted = file.delete();
                if (deleted) {
                    logger.info("文件删除成功：{}", filePath);
                    return R.ok().msg("文件删除成功");
                } else {
                    throw new BusinessException(500, "文件删除失败");
                }
            } else {
                throw new BusinessException(404, "文件不存在");
            }

        } catch (Exception e) {
            logger.error("删除文件失败：{}", fileUrl, e);
            throw new BusinessException(500, "删除文件失败：" + e.getMessage());
        }
    }

    /**
     * 验证文件
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "文件不能为空");
        }

        // 验证文件大小
        if (file.getSize() > maxSize) {
            throw new BusinessException(400, String.format("文件大小不能超过 %d MB", maxSize / 1024 / 1024));
        }

        // 验证文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new BusinessException(400, "文件名不能为空");
        }

        String fileExtension = getFileExtension(originalFilename);
        List<String> allowedTypeList = Arrays.asList(allowedTypes.toLowerCase().split(","));
        
        if (!allowedTypeList.contains(fileExtension.toLowerCase())) {
            throw new BusinessException(400, String.format("不支持的文件类型：%s，仅支持：%s", 
                    fileExtension, allowedTypes));
        }
    }

    /**
     * 生成文件存储路径
     */
    private String generateFilePath(MultipartFile file, String folder) {
        String uploadPath = fileUploadConfig.getUploadPath();
        
        // 将相对路径转换为绝对路径
        File baseDir = new File(uploadPath);
        if (!baseDir.isAbsolute()) {
            // 如果是相对路径，使用项目根目录或用户目录
            String userDir = System.getProperty("user.dir");
            baseDir = new File(userDir, uploadPath);
        }
        
        // 确保基础目录存在
        if (!baseDir.exists()) {
            baseDir.mkdirs();
        }
        
        // 按日期组织文件夹结构：uploads/folder/yyyy-MM-dd/
        String dateFolder = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        // 生成唯一文件名：UUID + 原文件扩展名
        String originalFilename = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFilename);
        String newFileName = UUID.randomUUID().toString() + "." + fileExtension;

        // 构建完整路径（使用File对象确保路径正确）
        File folderDir = StringUtils.hasText(folder) ? new File(baseDir, folder) : baseDir;
        File dateDir = new File(folderDir, dateFolder);
        File targetFile = new File(dateDir, newFileName);
        
        // 返回规范化的绝对路径
        return targetFile.getAbsolutePath();
    }

    /**
     * 生成文件访问URL
     */
    private String generateFileUrl(String filePath) {
        String uploadPath = fileUploadConfig.getUploadPath();
        String accessUrl = fileUploadConfig.getAccessUrl();
        
        // 获取上传目录的绝对路径
        File baseDir = new File(uploadPath);
        if (!baseDir.isAbsolute()) {
            String userDir = System.getProperty("user.dir");
            baseDir = new File(userDir, uploadPath);
        }
        String basePath = baseDir.getAbsolutePath();
        
        // 将绝对路径转换为相对于上传目录的路径
        String absoluteFilePath = new File(filePath).getAbsolutePath();
        String relativePath = absoluteFilePath.replace(basePath, "").replace(File.separator, "/");
        if (relativePath.startsWith("/")) {
            relativePath = relativePath.substring(1);
        }

        // 构建访问URL
        String baseUrl = accessUrl;
        if (!baseUrl.endsWith("/")) {
            baseUrl += "/";
        }
        
        return baseUrl + relativePath;
    }

    /**
     * 从URL中提取文件路径
     */
    private String extractFilePathFromUrl(String fileUrl) {
        String accessUrl = fileUploadConfig.getAccessUrl();
        String uploadPath = fileUploadConfig.getUploadPath();

        // 移除URL前缀，获取相对路径
        String relativePath = fileUrl.replace(accessUrl, "");
        if (relativePath.startsWith("/")) {
            relativePath = relativePath.substring(1);
        }

        // 转换回文件系统路径
        return uploadPath + File.separator + relativePath.replace("/", File.separator);
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(lastDotIndex + 1);
    }
}

