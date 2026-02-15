package com.example.studyroom.service.impl;

import com.alibaba.excel.EasyExcel;
import com.example.spring_seatreservation.Bean.R;
import com.example.spring_seatreservation.Bean.excel.SeatImportExcel;
import com.example.spring_seatreservation.Bean.excel.UserImportExcel;
import com.example.spring_seatreservation.exception.BusinessException;
import com.example.studyroom.mapper.SeatMapper;
import com.example.studyroom.mapper.UserMapper;
import com.example.studyroom.service.ImportService;
import com.example.studyroom.service.impl.listener.SeatImportListener;
import com.example.studyroom.service.impl.listener.UserImportListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 导入服务实现类
 */
@Service
public class ImportServiceImpl implements ImportService {

    private static final Logger logger = LoggerFactory.getLogger(ImportServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Override
    public R importUsers(MultipartFile file, String defaultPassword) {
        // 验证文件
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "文件不能为空");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            throw new BusinessException(400, "文件格式不正确，请上传Excel文件（.xlsx或.xls）");
        }

        // 如果未提供默认密码，使用默认值
        if (!StringUtils.hasText(defaultPassword)) {
            defaultPassword = "123456";
        }

        // 创建监听器
        UserImportListener listener = new UserImportListener(defaultPassword, userMapper);

        try {
            // 读取Excel文件
            EasyExcel.read(file.getInputStream(), UserImportExcel.class, listener)
                    .sheet(0) // 读取第一个sheet
                    .headRowNumber(1) // 跳过表头
                    .doRead();

            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("successCount", listener.getSuccessCount());
            result.put("failCount", listener.getFailCount());
            result.put("totalCount", listener.getSuccessCount() + listener.getFailCount());
            result.put("errorMessages", listener.getErrorMessages());

            logger.info("用户导入完成：成功{}条，失败{}条", 
                    listener.getSuccessCount(), listener.getFailCount());

            if (listener.getFailCount() > 0) {
                return R.ok()
                        .code(207) // 207 Multi-Status，部分成功
                        .msg(String.format("导入完成：成功%d条，失败%d条", 
                                listener.getSuccessCount(), listener.getFailCount()))
                        .data("data", result);
            } else {
                return R.ok()
                        .msg(String.format("导入成功：共%d条", listener.getSuccessCount()))
                        .data("data", result);
            }

        } catch (IOException e) {
            logger.error("读取Excel文件失败", e);
            throw new BusinessException(500, "读取文件失败：" + e.getMessage());
        } catch (Exception e) {
            logger.error("导入用户失败", e);
            throw new BusinessException(500, "导入失败：" + e.getMessage());
        }
    }

    @Override
    public R importSeats(MultipartFile file) {
        // 验证文件
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "文件不能为空");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            throw new BusinessException(400, "文件格式不正确，请上传Excel文件（.xlsx或.xls）");
        }

        // 创建监听器
        SeatImportListener listener = new SeatImportListener(seatMapper);

        try {
            // 读取Excel文件
            EasyExcel.read(file.getInputStream(), SeatImportExcel.class, listener)
                    .sheet(0) // 读取第一个sheet
                    .headRowNumber(1) // 跳过表头
                    .doRead();

            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("successCount", listener.getSuccessCount());
            result.put("failCount", listener.getFailCount());
            result.put("totalCount", listener.getSuccessCount() + listener.getFailCount());
            result.put("errorMessages", listener.getErrorMessages());

            logger.info("座位导入完成：成功{}条，失败{}条", 
                    listener.getSuccessCount(), listener.getFailCount());

            if (listener.getFailCount() > 0) {
                return R.ok()
                        .code(207) // 207 Multi-Status，部分成功
                        .msg(String.format("导入完成：成功%d条，失败%d条", 
                                listener.getSuccessCount(), listener.getFailCount()))
                        .data("data", result);
            } else {
                return R.ok()
                        .msg(String.format("导入成功：共%d条", listener.getSuccessCount()))
                        .data("data", result);
            }

        } catch (IOException e) {
            logger.error("读取Excel文件失败", e);
            throw new BusinessException(500, "读取文件失败：" + e.getMessage());
        } catch (Exception e) {
            logger.error("导入座位失败", e);
            throw new BusinessException(500, "导入失败：" + e.getMessage());
        }
    }
}




































































