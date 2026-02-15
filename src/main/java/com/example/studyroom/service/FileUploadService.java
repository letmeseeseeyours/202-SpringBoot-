package com.example.studyroom.service;

import com.example.spring_seatreservation.Bean.R;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传服务接口
 */
public interface FileUploadService {

    /**
     * 上传单个文件
     * @param file 文件
     * @param folder 存储文件夹（如：feedback、avatar等）
     * @return 上传结果（包含文件访问URL）
     */
    R uploadFile(MultipartFile file, String folder);

    /**
     * 上传多个文件
     * @param files 文件数组
     * @param folder 存储文件夹
     * @return 上传结果（包含文件访问URL列表）
     */
    R uploadFiles(MultipartFile[] files, String folder);

    /**
     * 删除文件
     * @param fileUrl 文件访问URL
     * @return 删除结果
     */
    R deleteFile(String fileUrl);
}




































































