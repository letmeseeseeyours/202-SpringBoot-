package com.example.studyroom.service.impl.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.example.spring_seatreservation.Bean.User;
import com.example.spring_seatreservation.Bean.excel.UserImportExcel;
import com.example.studyroom.mapper.UserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 用户导入监听器
 * 用于读取Excel并处理用户数据
 */
@Getter
@Setter
public class UserImportListener extends AnalysisEventListener<UserImportExcel> {

    private static final Logger logger = LoggerFactory.getLogger(UserImportListener.class);

    /**
     * 默认密码（如果Excel中密码为空，则使用此默认密码）
     */
    private String defaultPassword;

    /**
     * UserMapper
     */
    private UserMapper userMapper;

    /**
     * 密码加密器
     */
    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 成功导入的用户数量
     */
    private int successCount = 0;

    /**
     * 失败数量
     */
    private int failCount = 0;

    /**
     * 错误信息列表
     */
    private List<String> errorMessages = new ArrayList<>();

    /**
     * 已读取的数据列表（用于批量处理）
     */
    private List<UserImportExcel> dataList = new ArrayList<>();

    /**
     * 用于去重的集合（防止同一批次重复）
     */
    private Set<String> usernameSet = new HashSet<>();
    private Set<String> studentIdSet = new HashSet<>();
    private Set<String> phoneSet = new HashSet<>();

    /**
     * 批处理大小
     */
    private static final int BATCH_SIZE = 100;

    public UserImportListener(String defaultPassword, UserMapper userMapper) {
        this.defaultPassword = defaultPassword;
        this.userMapper = userMapper;
    }

    @Override
    public void invoke(UserImportExcel userExcel, AnalysisContext analysisContext) {
        // 获取当前行号（从0开始，Excel中是从1开始，所以+2）
        int rowNum = analysisContext.readRowHolder().getRowIndex() + 2;
        
        try {
            // 验证必填字段
            if (!StringUtils.hasText(userExcel.getUsername())) {
                errorMessages.add(String.format("第%d行：用户名不能为空", rowNum));
                failCount++;
                return;
            }

            // 检查批次内重复（同一Excel文件内重复）
            if (usernameSet.contains(userExcel.getUsername())) {
                errorMessages.add(String.format("第%d行：用户名[%s]在当前文件中重复", rowNum, userExcel.getUsername()));
                failCount++;
                return;
            }
            usernameSet.add(userExcel.getUsername());

            // 检查数据库中是否已存在
            User existingUser = userMapper.selectByUsername(userExcel.getUsername());
            if (existingUser != null) {
                errorMessages.add(String.format("第%d行：用户名[%s]已存在", rowNum, userExcel.getUsername()));
                failCount++;
                return;
            }

            // 检查学号唯一性（如果提供了学号）
            if (StringUtils.hasText(userExcel.getStudentId())) {
                if (studentIdSet.contains(userExcel.getStudentId())) {
                    errorMessages.add(String.format("第%d行：学号[%s]在当前文件中重复", rowNum, userExcel.getStudentId()));
                    failCount++;
                    return;
                }
                existingUser = userMapper.selectByStudentId(userExcel.getStudentId());
                if (existingUser != null) {
                    errorMessages.add(String.format("第%d行：学号[%s]已存在", rowNum, userExcel.getStudentId()));
                    failCount++;
                    return;
                }
                studentIdSet.add(userExcel.getStudentId());
            }

            // 检查手机号唯一性（如果提供了手机号）
            if (StringUtils.hasText(userExcel.getPhone())) {
                if (phoneSet.contains(userExcel.getPhone())) {
                    errorMessages.add(String.format("第%d行：手机号[%s]在当前文件中重复", rowNum, userExcel.getPhone()));
                    failCount++;
                    return;
                }
                existingUser = userMapper.selectByPhone(userExcel.getPhone());
                if (existingUser != null) {
                    errorMessages.add(String.format("第%d行：手机号[%s]已存在", rowNum, userExcel.getPhone()));
                    failCount++;
                    return;
                }
                phoneSet.add(userExcel.getPhone());
            }

            // 添加到数据列表
            dataList.add(userExcel);

            // 批量处理
            if (dataList.size() >= BATCH_SIZE) {
                saveBatch();
            }

        } catch (Exception e) {
            logger.error("处理第{}行数据时发生错误", rowNum, e);
            errorMessages.add(String.format("第%d行：处理失败 - %s", rowNum, e.getMessage()));
            failCount++;
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        // 处理剩余数据
        if (!dataList.isEmpty()) {
            saveBatch();
        }
        logger.info("用户导入完成，成功：{}，失败：{}", successCount, failCount);
    }

    /**
     * 批量保存用户
     */
    private void saveBatch() {
        for (UserImportExcel excel : dataList) {
            try {
                User user = convertToUser(excel);
                int result = userMapper.insert(user);
                if (result > 0) {
                    successCount++;
                } else {
                    failCount++;
                    errorMessages.add(String.format("用户名[%s]保存失败", excel.getUsername()));
                }
            } catch (Exception e) {
                logger.error("保存用户失败，用户名：{}", excel.getUsername(), e);
                failCount++;
                errorMessages.add(String.format("用户名[%s]保存失败 - %s", excel.getUsername(), e.getMessage()));
            }
        }
        dataList.clear();
    }

    /**
     * 将Excel实体转换为User实体
     */
    private User convertToUser(UserImportExcel excel) {
        User user = new User();
        user.setUsername(excel.getUsername());
        
        // 密码处理：如果Excel中有密码则使用，否则使用默认密码
        String password = StringUtils.hasText(excel.getPassword()) ? excel.getPassword() : defaultPassword;
        if (!StringUtils.hasText(password)) {
            // 如果默认密码也为空，使用默认值
            password = "123456";
        }
        user.setPassword(passwordEncoder.encode(password));
        
        user.setRealName(excel.getRealName());
        user.setStudentId(excel.getStudentId());
        user.setPhone(excel.getPhone());
        user.setEmail(excel.getEmail());
        
        // 状态转换
        if (StringUtils.hasText(excel.getStatus())) {
            if ("正常".equals(excel.getStatus()) || "0".equals(excel.getStatus())) {
                user.setStatus(0);
            } else if ("禁用".equals(excel.getStatus()) || "1".equals(excel.getStatus())) {
                user.setStatus(1);
            } else {
                user.setStatus(0); // 默认正常
            }
        } else {
            user.setStatus(0); // 默认正常
        }
        
        // 角色转换
        if (StringUtils.hasText(excel.getRole())) {
            if ("管理员".equals(excel.getRole()) || "1".equals(excel.getRole())) {
                user.setRole(1);
            } else {
                user.setRole(0); // 默认普通用户
            }
        } else {
            user.setRole(0); // 默认普通用户
        }
        
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        
        return user;
    }

    // 显式 getter，避免在未启用 Lombok 注解处理器时编译失败
    public int getSuccessCount() {
        return successCount;
    }

    public int getFailCount() {
        return failCount;
    }

    public List<String> getErrorMessages() {
        return errorMessages;
    }
}

