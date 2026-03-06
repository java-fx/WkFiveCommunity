package com.hubu.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.hubu.dto.StudentExcelDTO;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * 支付信息Excel监听器基础类
 */
@Slf4j
public class StudentExcelListener extends AnalysisEventListener<StudentExcelDTO> {

    // 批处理阈值
    private static final int BATCH_SIZE = 1000;
    // 缓存的数据列表
    private List<StudentExcelDTO> cachedDataList = new ArrayList<>(BATCH_SIZE);

    @Override
    public void invoke(StudentExcelDTO data, AnalysisContext context) {
        cachedDataList.add(data);

        // 达到批处理阈值时，处理数据
        if (cachedDataList.size() >= BATCH_SIZE) {
            processData(cachedDataList);
            // 清空缓存
            cachedDataList = new ArrayList<>(BATCH_SIZE);
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // 处理剩余数据
        if (!cachedDataList.isEmpty()) {
            processData(cachedDataList);
        }
        log.info("Excel数据解析完成");
    }

    /**
     * 处理一批数据的方法，可被子类重写
     */
    protected void processData(List<StudentExcelDTO> dataList) {
        log.info("处理一批数据，数量: {}", dataList.size());
        // 基础实现为空，由子类根据需求实现具体逻辑
    }
}
