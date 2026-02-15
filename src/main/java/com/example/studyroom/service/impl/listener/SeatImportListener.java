package com.example.studyroom.service.impl.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.example.spring_seatreservation.Bean.Seat;
import com.example.spring_seatreservation.Bean.excel.SeatImportExcel;
import com.example.studyroom.mapper.SeatMapper;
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
 * 座位导入监听器
 * 用于读取Excel并处理座位数据
 */
@Getter
@Setter
public class SeatImportListener extends AnalysisEventListener<SeatImportExcel> {

    private static final Logger logger = LoggerFactory.getLogger(SeatImportListener.class);

    /**
     * SeatMapper
     */
    private SeatMapper seatMapper;

    /**
     * 成功导入的座位数量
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
    private List<SeatImportExcel> dataList = new ArrayList<>();

    /**
     * 用于去重的集合（防止同一批次重复）
     * key格式：seatNumber_area
     */
    private Set<String> seatKeySet = new HashSet<>();

    /**
     * 批处理大小
     */
    private static final int BATCH_SIZE = 100;

    public SeatImportListener(SeatMapper seatMapper) {
        this.seatMapper = seatMapper;
    }

    @Override
    public void invoke(SeatImportExcel seatExcel, AnalysisContext analysisContext) {
        // 获取当前行号（从0开始，Excel中是从1开始，所以+2）
        int rowNum = analysisContext.readRowHolder().getRowIndex() + 2;
        
        try {
            // 验证必填字段
            if (!StringUtils.hasText(seatExcel.getSeatNumber())) {
                errorMessages.add(String.format("第%d行：座位编号不能为空", rowNum));
                failCount++;
                return;
            }

            if (!StringUtils.hasText(seatExcel.getArea())) {
                errorMessages.add(String.format("第%d行：区域不能为空", rowNum));
                failCount++;
                return;
            }

            // 检查批次内重复（同一Excel文件内重复）
            String seatKey = seatExcel.getSeatNumber() + "_" + seatExcel.getArea();
            if (seatKeySet.contains(seatKey)) {
                errorMessages.add(String.format("第%d行：座位[%s-%s]在当前文件中重复", 
                        rowNum, seatExcel.getArea(), seatExcel.getSeatNumber()));
                failCount++;
                return;
            }
            seatKeySet.add(seatKey);

            // 检查数据库中是否已存在
            Seat existingSeat = seatMapper.selectBySeatNumberAndArea(
                    seatExcel.getSeatNumber(), seatExcel.getArea());
            if (existingSeat != null) {
                errorMessages.add(String.format("第%d行：座位[%s-%s]已存在", 
                        rowNum, seatExcel.getArea(), seatExcel.getSeatNumber()));
                failCount++;
                return;
            }

            // 添加到数据列表
            dataList.add(seatExcel);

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
        logger.info("座位导入完成，成功：{}，失败：{}", successCount, failCount);
    }

    /**
     * 批量保存座位
     */
    private void saveBatch() {
        for (SeatImportExcel excel : dataList) {
            try {
                Seat seat = convertToSeat(excel);
                int result = seatMapper.insert(seat);
                if (result > 0) {
                    successCount++;
                } else {
                    failCount++;
                    errorMessages.add(String.format("座位[%s-%s]保存失败", 
                            excel.getArea(), excel.getSeatNumber()));
                }
            } catch (Exception e) {
                logger.error("保存座位失败，座位：{}-{}", excel.getArea(), excel.getSeatNumber(), e);
                failCount++;
                errorMessages.add(String.format("座位[%s-%s]保存失败 - %s", 
                        excel.getArea(), excel.getSeatNumber(), e.getMessage()));
            }
        }
        dataList.clear();
    }

    /**
     * 将Excel实体转换为Seat实体
     */
    private Seat convertToSeat(SeatImportExcel excel) {
        Seat seat = new Seat();
        seat.setSeatNumber(excel.getSeatNumber());
        seat.setArea(excel.getArea());
        seat.setFloor(excel.getFloor() != null ? excel.getFloor() : 1); // 默认1楼
        seat.setDescription(excel.getDescription());
        
        // 状态转换
        if (StringUtils.hasText(excel.getStatus())) {
            if ("空闲".equals(excel.getStatus()) || "0".equals(excel.getStatus())) {
                seat.setStatus(0);
            } else if ("已预约".equals(excel.getStatus()) || "1".equals(excel.getStatus())) {
                seat.setStatus(1);
            } else if ("维护中".equals(excel.getStatus()) || "2".equals(excel.getStatus())) {
                seat.setStatus(2);
            } else {
                seat.setStatus(0); // 默认空闲
            }
        } else {
            seat.setStatus(0); // 默认空闲
        }
        
        // 类型转换
        if (StringUtils.hasText(excel.getSeatType())) {
            if ("普通座位".equals(excel.getSeatType()) || "0".equals(excel.getSeatType())) {
                seat.setSeatType(0);
            } else if ("带电源座位".equals(excel.getSeatType()) || "1".equals(excel.getSeatType())) {
                seat.setSeatType(1);
            } else if ("静音区座位".equals(excel.getSeatType()) || "2".equals(excel.getSeatType())) {
                seat.setSeatType(2);
            } else {
                seat.setSeatType(0); // 默认普通座位
            }
        } else {
            seat.setSeatType(0); // 默认普通座位
        }
        
        seat.setCreateTime(LocalDateTime.now());
        seat.setUpdateTime(LocalDateTime.now());
        
        return seat;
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





























































