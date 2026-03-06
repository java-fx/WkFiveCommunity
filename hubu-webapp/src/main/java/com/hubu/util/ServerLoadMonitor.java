package com.hubu.util;

import com.hubu.dto.ServerLoadDTO;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;
import oshi.util.Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * 服务器负载监控工具类（单例模式，修正CPU使用率计算逻辑）
 * 支持跨平台（Windows/Linux/macOS）
 */
public class ServerLoadMonitor {
    private static final Logger log = LoggerFactory.getLogger(ServerLoadMonitor.class);
    // 单例实例
    private static volatile ServerLoadMonitor instance;
    // Oshi核心对象（初始化成本高，单例复用）
    private final SystemInfo systemInfo;
    private final HardwareAbstractionLayer hal;
    private final OperatingSystem os;

    // CPU ticks索引常量（对应CentralProcessor.TickType）
    private static final int TICK_USER = 0;
    private static final int TICK_NICE = 1;
    private static final int TICK_SYSTEM = 2;
    private static final int TICK_IDLE = 3;
    private static final int TICK_IOWAIT = 4;
    private static final int TICK_IRQ = 5;
    private static final int TICK_SOFTIRQ = 6;
    private static final int TICK_STEAL = 7;

    // 私有化构造方法
    private ServerLoadMonitor() {
        try {
            // 初始化Oshi核心对象
            this.systemInfo = new SystemInfo();
            this.hal = systemInfo.getHardware();
            this.os = systemInfo.getOperatingSystem();
            log.info("Oshi初始化成功，操作系统：{}", os);
        } catch (Exception e) {
            log.error("Oshi初始化失败", e);
            throw new RuntimeException("服务器负载监控工具初始化失败", e);
        }
    }

    /**
     * 获取单例实例
     */
    public static ServerLoadMonitor getInstance() {
        if (instance == null) {
            synchronized (ServerLoadMonitor.class) {
                if (instance == null) {
                    instance = new ServerLoadMonitor();
                }
            }
        }
        return instance;
    }

    /**
     * 获取完整的服务器负载数据
     * @return 负载数据DTO
     */
    public ServerLoadDTO getServerLoad() {
        ServerLoadDTO loadDTO = new ServerLoadDTO();
        try {
            // 1. 获取CPU信息（修正后的计算逻辑）
            this.fillCpuInfo(loadDTO);
            // 2. 获取内存信息
            this.fillMemoryInfo(loadDTO);
            // 3. 获取磁盘信息
            this.fillDiskInfo(loadDTO);
            // 4. 获取系统基础信息
            this.fillSystemInfo(loadDTO);

            log.info("服务器负载数据采集成功");
        } catch (Exception e) {
            log.error("服务器负载数据采集失败", e);
            throw new RuntimeException("采集服务器负载数据失败", e);
        }
        return loadDTO;
    }

    /**
     * 填充CPU信息（手动计算CPU使用率，稳定无异常）
     */
    private void fillCpuInfo(ServerLoadDTO dto) {
        CentralProcessor processor = hal.getProcessor();
        // CPU核心数
        dto.setCpuCoreCount(processor.getLogicalProcessorCount());

        // ========== 修正：手动计算CPU使用率 ==========
        // 1. 获取初始ticks
        long[] prevTicks = processor.getSystemCpuLoadTicks();
        // 休眠1秒（必须，保证差值有效）
        Util.sleep(1000);
        // 2. 获取当前ticks
        long[] currTicks = processor.getSystemCpuLoadTicks();

        // 3. 计算ticks差值
        long prevUser = prevTicks[TICK_USER];
        long prevNice = prevTicks[TICK_NICE];
        long prevSystem = prevTicks[TICK_SYSTEM];
        long prevIdle = prevTicks[TICK_IDLE];
        long prevIOWait = prevTicks[TICK_IOWAIT];
        long prevIrq = prevTicks[TICK_IRQ];
        long prevSoftIrq = prevTicks[TICK_SOFTIRQ];
        long prevSteal = prevTicks[TICK_STEAL];

        long currUser = currTicks[TICK_USER];
        long currNice = currTicks[TICK_NICE];
        long currSystem = currTicks[TICK_SYSTEM];
        long currIdle = currTicks[TICK_IDLE];
        long currIOWait = currTicks[TICK_IOWAIT];
        long currIrq = currTicks[TICK_IRQ];
        long currSoftIrq = currTicks[TICK_SOFTIRQ];
        long currSteal = currTicks[TICK_STEAL];

        // 4. 计算总耗时和空闲耗时
        long totalPrev = prevUser + prevNice + prevSystem + prevIdle + prevIOWait + prevIrq + prevSoftIrq + prevSteal;
        long totalCurr = currUser + currNice + currSystem + currIdle + currIOWait + currIrq + currSoftIrq + currSteal;
        long totalDiff = totalCurr - totalPrev;

        long idlePrev = prevIdle + prevIOWait;
        long idleCurr = currIdle + currIOWait;
        long idleDiff = idleCurr - idlePrev;

        // 5. 计算CPU使用率（避免除零/NaN/负数）
        double cpuUsage;
        if (totalDiff <= 0) {
            cpuUsage = 0.0;
        } else {
            cpuUsage = 100.0 * (totalDiff - idleDiff) / totalDiff;
        }

        // 6. 数值校验（确保在0-100之间）
        cpuUsage = Math.max(0.0, Math.min(100.0, cpuUsage));
        // 保留两位小数
        dto.setCpuUsage(Math.round(cpuUsage * 100.0) / 100.0);

        // 系统负载均值（Linux/macOS有效，Windows返回0）
        double[] loadAverage = processor.getSystemLoadAverage(3);
        // 负载均值校验（替换NaN为0）
        for (int i = 0; i < loadAverage.length; i++) {
            if (Double.isNaN(loadAverage[i])) {
                loadAverage[i] = 0.0;
            }
        }
        dto.setLoadAverage(loadAverage);
    }

    /**
     * 填充内存信息
     */
    private void fillMemoryInfo(ServerLoadDTO dto) {
        GlobalMemory memory = hal.getMemory();
        long totalMem = memory.getTotal();
        long usedMem = totalMem - memory.getAvailable();

        dto.setTotalMemory(totalMem);
        dto.setUsedMemory(usedMem);
        // 内存使用率校验
        double memoryUsage = totalMem <= 0 ? 0.0 : (double) usedMem / totalMem * 100;
        memoryUsage = Math.max(0.0, Math.min(100.0, memoryUsage));
        dto.setMemoryUsage(Math.round(memoryUsage * 100.0) / 100.0);

 //       dto.setSwapUsed(memory.gets());
//        dto.setSwapTotal(memory.getSwapTotal());
    }

    /**
     * 填充磁盘信息
     */
    private void fillDiskInfo(ServerLoadDTO dto) {
        List<OSFileStore> fileStores = os.getFileSystem().getFileStores();
        List<ServerLoadDTO.DiskInfo> diskList = new ArrayList<>();

        for (OSFileStore store : fileStores) {
            // 过滤空磁盘/虚拟磁盘
            if (store.getTotalSpace() <= 0 || store.getMount().isEmpty()) {
                continue;
            }
            ServerLoadDTO.DiskInfo diskInfo = new ServerLoadDTO.DiskInfo();
            diskInfo.setMountPoint(store.getMount());
            diskInfo.setTotalSpace(store.getTotalSpace());

            long usedSpace = store.getTotalSpace() - store.getUsableSpace();
            // 磁盘使用率校验
            double diskUsage = store.getTotalSpace() <= 0 ? 0.0 : (double) usedSpace / store.getTotalSpace() * 100;
            diskUsage = Math.max(0.0, Math.min(100.0, diskUsage));

            diskInfo.setUsedSpace(usedSpace);
            diskInfo.setDiskUsage(Math.round(diskUsage * 100.0) / 100.0);

            diskList.add(diskInfo);
        }
        dto.setDiskList(diskList);
    }

    /**
     * 填充系统基础信息
     */
    private void fillSystemInfo(ServerLoadDTO dto) {
        dto.setOsName(os + " " + os.getVersionInfo().getVersion());
        dto.setHostName(os.getNetworkParams().getHostName());
        dto.setSystemUptime(os.getSystemUptime());
    }

    // -------------------- 工具方法：格式化输出 --------------------
    /**
     * 字节数格式化（B/KB/MB/GB/TB）
     */
    public static String formatBytes(long bytes) {
        if (bytes < 0) return "0 B";
        if (bytes < 1024) return bytes + " B";

        int unit = 1024;
        int exp = (int) (Math.log(bytes) / Math.log(unit));
        String pre = "KMGTPE".charAt(exp - 1) + "";
        return String.format("%.2f %sB", bytes / Math.pow(unit, exp), pre);
    }

    /**
     * 秒数格式化为 天-时:分:秒
     */
    public static String formatUptime(long seconds) {
        if (seconds < 0) return "0天 00:00:00";

        long days = seconds / 86400;
        long hours = (seconds % 86400) / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;
        return String.format("%d天 %02d:%02d:%02d", days, hours, minutes, secs);
    }
}
