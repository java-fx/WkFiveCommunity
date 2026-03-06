package com.hubu.dto;

import lombok.Data;
import java.util.List;

/**
 * 服务器负载数据封装类
 * 包含CPU、内存、磁盘、系统基础信息
 */
@Data
public class ServerLoadDTO {
    // CPU信息
    private double cpuUsage;          // CPU使用率(%)
    private int cpuCoreCount;         // CPU逻辑核心数
    private double[] loadAverage;     // 系统负载均值(1/5/15分钟)

    // 内存信息
    private long totalMemory;         // 总内存(字节)
    private long usedMemory;          // 已使用内存(字节)
    private double memoryUsage;       // 内存使用率(%)
    private long swapUsed;            // 交换分区已使用(字节)
    private long swapTotal;           // 交换分区总大小(字节)

    // 磁盘信息
    private List<DiskInfo> diskList;

    // 系统信息
    private String osName;            // 操作系统名称
    private String hostName;          // 主机名
    private long systemUptime;        // 系统运行时间(秒)

    /**
     * 磁盘分区信息
     */
    @Data
    public static class DiskInfo {
        private String mountPoint;    // 挂载点
        private long totalSpace;       // 总空间(字节)
        private long usedSpace;        // 已使用空间(字节)
        private double diskUsage;      // 磁盘使用率(%)
    }
}
