package com.hubu.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.hubu.listener.StudentExcelListener;
import com.hubu.dto.StudentExcelDTO;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Service
@Slf4j
public class StudentExcelService {

    // 分批处理的批次大小
  //  private static final int BATCH_SIZE = 1000;
    // 最大内存中保留的数据量
    private static final int MAX_MEMORY_SIZE = 1000;
    // 临时文件存储目录
    private static final String TEMP_DIR = System.getProperty("java.io.tmpdir") + File.separator + "excel_temp";
    // 并行读取超时时间（小时）
    private static final int PARALLEL_TIMEOUT_HOURS = 1;

    public StudentExcelService() {
        // 初始化临时目录并检查结果
        initializeTempDirectory();
    }

    /**
     * 初始化临时目录并处理可能的创建失败
     */
    private void initializeTempDirectory() {
        File tempDir = new File(TEMP_DIR);
        if (!tempDir.exists()) {
            log.info("尝试创建临时目录: {}", TEMP_DIR);
            // 检查目录创建结果
            boolean created = tempDir.mkdirs();
            if (created) {
                log.info("临时目录创建成功: {}", TEMP_DIR);
            } else {
                // 目录创建失败时抛出异常，避免后续操作出错
                log.error("无法创建临时目录: {}", TEMP_DIR);
                throw new RuntimeException("初始化失败: 无法创建临时目录 " + TEMP_DIR);
            }
        } else if (!tempDir.isDirectory()) {
            // 路径存在但不是目录的情况
            log.error("指定的临时路径不是目录: {}", TEMP_DIR);
            throw new RuntimeException("初始化失败: 临时路径不是目录 " + TEMP_DIR);
        } else {
            log.info("临时目录已存在: {}", TEMP_DIR);
        }
    }

    /**
     * 读取Excel文件并返回所有数据的List集合
     */
    public List<StudentExcelDTO> readExcelToList(String filePath) {
        log.info("开始读取Excel文件: {}", filePath);

        CachedPaymentListener listener = new CachedPaymentListener();

        try {
            EasyExcel.read(filePath, StudentExcelDTO.class, listener)
                    .sheet()
                    .doRead();

            log.info("Excel文件读取完成，共获取 {} 条数据", listener.getTotalCount());
            return listener.getAllData();
        } catch (Exception e) {
            log.error("读取Excel文件失败", e);
            throw new RuntimeException("Excel读取失败: " + e.getMessage());
        }
    }

    /**
     * 带缓存功能的监听器
     */
    @Getter
    private static class CachedPaymentListener extends StudentExcelListener {
        private final List<StudentExcelDTO> allData = new ArrayList<>();
        private int totalCount = 0;

        protected void processData(List<StudentExcelDTO> dataList) {
            allData.addAll(dataList);
            totalCount += dataList.size();

            if (totalCount % 10000 == 0) {
                log.info("已读取 {} 条数据，当前内存中数据量: {}", totalCount, allData.size());
                System.gc();
            }
        }
    }

    /**
     * 写入大量数据到Excel并返回List集合
     */
    public List<StudentExcelDTO> writeExcelAndReturnList(String filePath, Supplier<List<StudentExcelDTO>> dataSupplier) {
        log.info("开始写入Excel文件: {}", filePath);

        List<String> tempFilePaths = new ArrayList<>();
        List<StudentExcelDTO> memoryData = new ArrayList<>();
        int tempFileIndex = 0;
        ExcelWriter excelWriter = null;

        try {
            // 创建样式策略
            WriteCellStyle headStyle = new WriteCellStyle();
            headStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
            WriteCellStyle contentStyle = new WriteCellStyle();
            contentStyle.setHorizontalAlignment(HorizontalAlignment.LEFT);
            HorizontalCellStyleStrategy styleStrategy = new HorizontalCellStyleStrategy(headStyle, contentStyle);

            // 初始化ExcelWriter
            excelWriter = EasyExcel.write(filePath, StudentExcelDTO.class)
                    .registerWriteHandler(styleStrategy)
                    .build();
            WriteSheet writeSheet = EasyExcel.writerSheet("支付信息").build();

            // 分批处理数据
            int page = 0;
            List<StudentExcelDTO> batchData;
            do {
                page++;
                batchData = dataSupplier.get();
                if (batchData != null && !batchData.isEmpty()) {
                    memoryData.addAll(batchData);
                    excelWriter.write(batchData, writeSheet);

                    // 内存优化逻辑
                    if (memoryData.size() >= MAX_MEMORY_SIZE) {
                        log.info("已累计 {} 条数据，触发内存优化", memoryData.size());
                        String tempFilePath = writeToTempFile(memoryData, tempFileIndex++);
                        tempFilePaths.add(tempFilePath);
                        memoryData.clear();
                        System.gc();
                        log.info("内存优化完成，临时文件: {}", tempFilePath);
                    }

                    log.info("第 {} 批数据写入完成，累计处理: {} 条",
                            page, (tempFileIndex * MAX_MEMORY_SIZE) + memoryData.size());
                }
            } while (batchData != null && !batchData.isEmpty());

            // 合并所有数据
            List<StudentExcelDTO> allData = mergeAllData(memoryData, tempFilePaths);
            log.info("Excel文件写入完成，共写入 {} 条数据", allData.size());
            return allData;
        } catch (Exception e) {
            log.error("写入Excel过程中发生错误", e);
            throw new RuntimeException("Excel写入失败: " + e.getMessage());
        } finally {
            // 确保资源关闭
            closeExcelWriter(excelWriter, "主ExcelWriter");
            // 清理临时文件
            cleanTempFiles(tempFilePaths);
        }
    }

    /**
     * 安全关闭ExcelWriter的工具方法
     */
    private void closeExcelWriter(ExcelWriter writer, String name) {
        if (writer != null) {
            try {
                writer.finish();
                log.info("{} 已成功关闭", name);
            } catch (Exception e) {
                log.error("关闭{}时发生错误", name, e);
            }
        }
    }

    /**
     * 将数据写入临时文件
     */
    private String writeToTempFile(List<StudentExcelDTO> data, int index) {
        ExcelWriter tempWriter = null;
        try {
            String fileName = "temp_data_" + index + "_" + System.currentTimeMillis() + ".xlsx";
            Path tempPath = Paths.get(TEMP_DIR, fileName);

            tempWriter = EasyExcel.write(tempPath.toFile(), StudentExcelDTO.class)
                    .build();
            WriteSheet tempSheet = EasyExcel.writerSheet("temp").build();
            tempWriter.write(data, tempSheet);

            return tempPath.toString();
        } catch (Exception e) {
            log.error("写入临时文件失败", e);
            throw new RuntimeException("内存优化失败: " + e.getMessage());
        } finally {
            closeExcelWriter(tempWriter, "临时文件ExcelWriter");
        }
    }

    /**
     * 合并内存数据和临时文件数据
     */
    private List<StudentExcelDTO> mergeAllData(List<StudentExcelDTO> memoryData, List<String> tempFilePaths) {
        List<StudentExcelDTO> allData = new ArrayList<>(memoryData);

        for (String tempFilePath : tempFilePaths) {
            log.info("正在合并临时文件数据: {}", tempFilePath);
            CachedPaymentListener listener = new CachedPaymentListener();
            EasyExcel.read(tempFilePath, StudentExcelDTO.class, listener)
                    .sheet()
                    .doRead();
            allData.addAll(listener.getAllData());
        }

        return allData;
    }

    /**
     * 清理临时文件
     */
    private void cleanTempFiles(List<String> tempFilePaths) {
        for (String tempPath : tempFilePaths) {
            try {
                Files.deleteIfExists(Paths.get(tempPath));
                log.info("已清理临时文件: {}", tempPath);
            } catch (IOException e) {
                log.warn("清理临时文件失败: {}", tempPath, e);
            }
        }
    }

    /**
     * 并行读取Excel
     */
    public List<StudentExcelDTO> parallelReadExcelToList(String filePath, int threadCount) throws InterruptedException {
        log.info("开始并行读取Excel文件: {}，线程数: {}", filePath, threadCount);

        List<StudentExcelDTO> result = new ArrayList<>();
        CountDownLatch latch = new CountDownLatch(threadCount);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadIndex = i;
            executor.submit(() -> {
                try {
                    CachedPaymentListener listener = new CachedPaymentListener();
                    EasyExcel.read(filePath, StudentExcelDTO.class, listener)
                            .sheet()
                            .doRead();

                    synchronized (result) {
                        result.addAll(listener.getAllData());
                    }
                    log.info("线程 {} 完成，读取数据: {} 条", threadIndex, listener.getTotalCount());
                } finally {
                    latch.countDown();
                }
            });
        }

        // 等待所有线程完成，检查超时情况
        boolean completed = latch.await(PARALLEL_TIMEOUT_HOURS, TimeUnit.HOURS);
        if (!completed) {
            log.error("并行读取Excel超时，{}小时内未完成所有线程", PARALLEL_TIMEOUT_HOURS);
            throw new InterruptedException("并行读取Excel超时，超过" + PARALLEL_TIMEOUT_HOURS + "小时");
        }

        // 关闭线程池
        executor.shutdown();
        // 等待线程池完全关闭
        if (!executor.awaitTermination(1, TimeUnit.MINUTES)) {
            log.warn("线程池未能在1分钟内完全关闭，强制关闭剩余线程");
            executor.shutdownNow();
        }

        log.info("并行读取完成，总数据量: {} 条", result.size());
        return result;
    }
}
