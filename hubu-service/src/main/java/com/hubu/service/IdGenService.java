package com.hubu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hubu.entity.IdGen;
import com.hubu.exception.ServiceException;

import java.util.Date;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author fengx
 * @since 2019-02-22
 */
public interface IdGenService extends IService<IdGen> {

    Long generateAutoId(String seqId) throws ServiceException;


    Long generateNumericId(String seqId) throws ServiceException;


    String generateStringId(String seqId) throws ServiceException;


    void lock(String seqId) throws ServiceException;

    void unlock(String seqId) throws ServiceException;

    String generateId(String seqId, Object... args) throws ServiceException;

    String generateDateId(String seqId, Date date, Object... args) throws ServiceException;

    String generateDateId(String seqId) throws ServiceException;


}
