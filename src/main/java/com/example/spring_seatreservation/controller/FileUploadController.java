package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import com.example.studyroom.service.FileUploadService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

/**
 * 文件上传控制器
 */
@Api(tags = "文件上传")
@RestController
@RequestMapping("/upload")
public class FileUploadController {

    @Autowired
    private FileUploadService fileUploadService;

    /**
     * 上传单个文件
     */
    @ApiOperation(value = "上传单个文件", notes = "支持上传图片文件（jpg、png、gif等），需要Token。文件会按日期组织存储")
    @PostMapping("/single")
    public R uploadSingleFile(
            @ApiParam(value = "文件", required = true) @RequestParam("file") MultipartFile file,
            @ApiParam(value = "存储文件夹（可选，如：feedback、avatar等）", example = "feedback") 
            @RequestParam(required = false, defaultValue = "common") String folder,
            HttpServletRequest request) {
        // 验证登录（可选，根据需求决定是否要求登录）
        // Long userId = RequestUtil.getUserId(request);
        
        return fileUploadService.uploadFile(file, folder);
    }

    /**
     * 上传多个文件
     */
    @ApiOperation(value = "上传多个文件", notes = "支持批量上传图片文件，需要Token")
    @PostMapping("/multiple")
    public R uploadMultipleFiles(
            @ApiParam(value = "文件数组", required = true) @RequestParam("files") MultipartFile[] files,
            @ApiParam(value = "存储文件夹（可选）", example = "feedback") 
            @RequestParam(required = false, defaultValue = "common") String folder,
            HttpServletRequest request) {
        // 验证登录（可选）
        // Long userId = RequestUtil.getUserId(request);
        
        return fileUploadService.uploadFiles(files, folder);
    }

    /**
     * 删除文件
     */
    @ApiOperation(value = "删除文件", notes = "根据文件URL删除文件，需要Token")
    @DeleteMapping("/delete")
    public R deleteFile(
            @ApiParam(value = "文件访问URL", required = true) @RequestParam("url") String fileUrl,
            HttpServletRequest request) {
        // 验证登录（可选）
        // Long userId = RequestUtil.getUserId(request);
        
        return fileUploadService.deleteFile(fileUrl);
    }
}

