package com.hubu.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hubu.entity.IdGen;
import com.hubu.exception.ServiceException;
import com.hubu.mapper.IdGenMapper;
import com.hubu.service.IdGenService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * <p>
 * IdGenService实现类　生成全局唯一性主键
 * </p>
 *
 * @author fengx
 * @since 2019-02-22
 */
@Service
@Slf4j
public class IdGenServiceImpl extends ServiceImpl<IdGenMapper, IdGen> implements IdGenService {

    // 使用ConcurrentHashMap存储锁，确保线程安全的锁创建
    private final Map<String, ReentrantLock> locks = new ConcurrentHashMap<>();


    /**
     * 生成数字ID（入口方法）
     */
    @Override
    @Transactional(rollbackFor = ServiceException.class, isolation = Isolation.REPEATABLE_READ)
    public Long generateNumericId(String seqId) throws ServiceException {
        IdGen idVal = generateId(seqId);
        return idVal.getLastIdValue();
    }

    /**
     * 生成自动ID（带锁，入口方法）
     */
    @Override
    @Transactional(rollbackFor = ServiceException.class, isolation = Isolation.REPEATABLE_READ)
    public Long generateAutoId(String seqId) throws ServiceException {
        lock(seqId);
        try {
            // 强制刷新数据库状态，避免读取缓存
            baseMapper.refresh(seqId);
            IdGen idVal = generateId(seqId);
            return idVal.getLastIdValue();
        } finally {
            unlock(seqId);
        }
    }

    /**
     * 生成字符串类型序列号
     */
    @Override
    @Transactional(rollbackFor = ServiceException.class, isolation = Isolation.REPEATABLE_READ)
    public String generateStringId(String seqId) throws ServiceException {
        IdGen idVal = generateId(seqId);
        String fmt = idVal.getIdFormat();
        if (StringUtils.isEmpty(fmt)) {
            return idVal.getLastIdValue().toString();
        }
        // 使用String.format避免数字格式化问题
        return String.format(fmt, idVal.getLastIdValue().toString());
    }

    /**
     * 生成带自定义参数的ID
     */
    @Override
    @Transactional(rollbackFor = ServiceException.class, isolation = Isolation.REPEATABLE_READ)
    public String generateId(String seqId, Object... args) throws ServiceException {
        IdGen idVal = generateId(seqId);
        String fmt = idVal.getIdFormat();
        if (StringUtils.isEmpty(fmt)) {
            return idVal.getLastIdValue().toString();
        }
        // 构造包含序列号的参数数组
        Object[] params = new Object[args.length + 1];
        params[0] = idVal.getLastIdValue().toString();
        System.arraycopy(args, 0, params, 1, args.length);
        return String.format(fmt, params);
    }

    /**
     * 生成带指定日期的ID
     */
    @Override
    @Transactional(rollbackFor = ServiceException.class, isolation = Isolation.REPEATABLE_READ)
    public String generateDateId(String seqId, Date date, Object... args) throws ServiceException {
        IdGen idVal = generateId(seqId);
        String fmt = idVal.getIdFormat();
        if (StringUtils.isEmpty(fmt)) {
            return new SimpleDateFormat("yyyyMMdd").format(date) + "-" + idVal.getLastIdValue();
        }
        // 确保日期格式正确
        Object[] formattedParams = {idVal.getLastIdValue(), date};

        // 5. 格式化生成结果
        return  MessageFormat.format(fmt, formattedParams);


    }

    /**
     * 生成带当前日期的ID
     */
    @Override
    @Transactional(rollbackFor = ServiceException.class, isolation = Isolation.REPEATABLE_READ)
    public String generateDateId(String seqId) throws ServiceException {
        return generateDateId(seqId, new Date());
    }

    /**
     * 按seqId加锁（支持重入）
     */
    @Override
    public void lock(String seqId) throws ServiceException {
        // 原子化创建锁，使用公平锁避免线程饥饿
        ReentrantLock lock = locks.computeIfAbsent(seqId, k -> new ReentrantLock(true));

        // 已经持有锁则直接返回（支持重入）
        if (lock.isHeldByCurrentThread()) {
            return;
        }

        try {
            // 延长超时时间到10秒，应对高并发
            if (!lock.tryLock(10000, TimeUnit.MILLISECONDS)) {
                throw new ServiceException("生成主键[" + seqId + "]时加锁超时，请稍后重试");
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("生成主键[" + seqId + "]时加锁异常", e);
        }
    }

    /**
     * 按seqId解锁
     */
    @Override
    public void unlock(String seqId) {
        ReentrantLock lock = locks.get(seqId);
        if (lock != null && lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }


    /**
     * 核心ID生成逻辑（带乐观锁和重试机制）
     */
    public IdGen generateId(String seqId) throws ServiceException {
        try {
            int retryCount = 0;
            while (retryCount < 3) { // 最多重试3次
                // 1. 查询并加行锁（FOR UPDATE），防止并发查询到相同值
                IdGen idGen = baseMapper.selectByIdForUpdate(seqId);
                if (idGen == null) {
                    throw new ServiceException("未找到主键生成规则，seqId=" + seqId);
                }

                // 2. 检查复位
                checkResetCycle(idGen);

                // 3. 计算新值
                long oldValue = idGen.getLastIdValue();
                long newValue = oldValue + idGen.getStep();

                // 4. 带版本号更新（乐观锁控制）
                idGen.setLastUpdate(System.currentTimeMillis());
                idGen.setLastIdValue(newValue);
                int rows = baseMapper.updateByIdWithVersion(idGen); // 基于版本号的更新

                if (rows > 0) { // 更新成功
                    return idGen.clone();
                }

                // 更新失败，重试
                retryCount++;
                log.warn("主键[{}]并发更新冲突，正在重试（第{}次）", seqId, retryCount);
                Thread.sleep(10); // 短暂等待后重试
            }

            throw new ServiceException("主键[" + seqId + "]并发更新失败，已达最大重试次数");
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("主键[{}]生成错误", seqId, e);
            throw new ServiceException("主键[" + seqId + "]生成失败", e);
        }
    }


    /**
     * 检查并处理周期复位
     */
    private void checkResetCycle(IdGen idGen) {
        Integer resetCycle = idGen.getResetCycle();
        if (resetCycle == null || resetCycle == 0) {
            return;
        }

        Calendar today = Calendar.getInstance();
        Calendar lastUpdateCal = Calendar.getInstance();
        lastUpdateCal.setTimeInMillis(idGen.getLastUpdate());

        boolean needReset;
        switch (resetCycle) {
            case Calendar.YEAR:
                needReset = today.get(Calendar.YEAR) != lastUpdateCal.get(Calendar.YEAR);
                break;
            case Calendar.MONTH:
                int currentYM = today.get(Calendar.YEAR) * 100 + today.get(Calendar.MONTH);
                int lastYM = lastUpdateCal.get(Calendar.YEAR) * 100 + lastUpdateCal.get(Calendar.MONTH);
                needReset = currentYM != lastYM;
                break;
            case Calendar.WEEK_OF_YEAR:
                int currentYW = today.get(Calendar.YEAR) * 100 + today.get(Calendar.WEEK_OF_YEAR);
                int lastYW = lastUpdateCal.get(Calendar.YEAR) * 100 + lastUpdateCal.get(Calendar.WEEK_OF_YEAR);
                needReset = currentYW != lastYW;
                break;
            case Calendar.DAY_OF_YEAR:
            case Calendar.DATE:
            default:
                int currentYMD = today.get(Calendar.YEAR) * 10000
                        + (today.get(Calendar.MONTH) + 1) * 100
                        + today.get(Calendar.DATE);
                int lastYMD = lastUpdateCal.get(Calendar.YEAR) * 10000
                        + (lastUpdateCal.get(Calendar.MONTH) + 1) * 100
                        + lastUpdateCal.get(Calendar.DATE);
                needReset = currentYMD != lastYMD;
        }

        if (needReset) {
            log.info("IdGen[seqId={}]按周期复位，复位前lastValue={}，复位后lastValue={}",
                    idGen.getSequenceId(), idGen.getLastIdValue(), idGen.getStartValue() - idGen.getStep());
            idGen.setLastIdValue(idGen.getStartValue() - idGen.getStep());
            idGen.setLastUpdate(System.currentTimeMillis());
            // 复位操作也需要版本控制
            baseMapper.updateByIdWithVersion(idGen);
        }
    }
}
