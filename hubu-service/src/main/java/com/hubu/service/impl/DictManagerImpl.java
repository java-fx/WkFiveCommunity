package com.hubu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.hubu.config.OnStartApplication;
import com.hubu.entity.Dictionary;
import com.hubu.service.DictManager;
import com.hubu.service.DictService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by fengx on 17-8-21.
 * <p>
 * 字典管理Service  将字典缓存到内存中
 */
@Service
@Slf4j
public class DictManagerImpl extends OnStartApplication implements DictManager {

    private DictService dictionaryService;

    /**
     * type as cluster index
     */
    private final Map<String, Map<String, Dictionary>> type_dicts;
    /**
     * 字典基于DID 索引
     */
    private final Map<String, Dictionary> dicts;

    private final List<Dictionary> root;

    private long lastUpdate;


    public DictManagerImpl() {
        type_dicts = Maps.newConcurrentMap();
        dicts = Maps.newConcurrentMap();
        root = Lists.newArrayList();
        lastUpdate = System.currentTimeMillis();
    }

    /**
     * 装入时处理
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void reload() {
        type_dicts.clear();
        root.clear();
        dicts.clear();
        lastUpdate = System.currentTimeMillis();
        List<Dictionary> all = dictionaryService.list(new QueryWrapper<>());

        for (Dictionary dict : all) {
            dicts.put(dict.getDid(), dict);

            if (!dict.isActive()) {
                continue;
            }
            String type = dict.getType();

            Map<String, Dictionary> dd =
                    type_dicts.computeIfAbsent(type, k -> new LinkedHashMap<>());
            dd.put(dict.getHardCode(), dict);

            if (dict.isRoot()) {
                root.add(dict);
            }
        }

        for (Dictionary dict : all) {
            if (dict.isRoot() || !dict.isActive()) {
                continue;
            }
            Dictionary pdict = dicts.get(dict.getPId());
            if (pdict != null) {
                pdict.addChild(dict);
            }
        }

        all.stream().filter(e -> e.getChildren() != null)//
                .forEach(e -> {
                    List<Dictionary> cld = e.getChildren();
                    Collections.sort(cld);
                    ((ArrayList<?>) cld).trimToSize();
                });
    }

    @Override
    public Dictionary get(String id) {
        return dicts.get(id);
    }

    @SuppressWarnings("unused")
    public Map<String, Dictionary> lookUpByType(String type) {
        return type_dicts.get(type);
    }

    @Override
    public Dictionary lookUpByCode(String type, String code) {
        Map<String, Dictionary> m = type_dicts.get(type);
        return m != null ? m.get(code) : null; // 避免NPE
    }

    @Override
    public List<Dictionary> lookupByName(String type, String name) {
        Map<String, Dictionary> m = type_dicts.get(type);
        return m == null ? Lists.newArrayList() : m.values()//
                .stream()//
                .filter(e -> e.getName() != null //
                        && e.getName().contains(name))//
                .collect(Collectors.toList());
    }

    @Override
    public List<Dictionary> lookupByName(String name) {
        return dicts.values() //
                .stream() //
                .filter(e -> e.getName() != null //
                        && e.getName().contains(name))//
                .collect(Collectors.toList());
    }

    @SuppressWarnings("unused")
    public List<Dictionary> getRootDictionary() {
        return this.root;
    }

    @Transactional
    @Override
    public void add(Dictionary dict) {
        dict.setLastUpdate(System.currentTimeMillis());
        dictionaryService.save(dict);
        reload();
    }

    @Transactional
    @Override
    public void update(Dictionary dict) {
        dict.setLastUpdate(System.currentTimeMillis());
        dictionaryService.saveOrUpdate(dict);

        // 事务提交后刷新缓存
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        // 获取当前对象的代理实例，触发事务拦截
                        // update方法中通过TransactionSynchronization在事务提交后调用reload()，
                        // 但reload()方法本身标注了@Transactional(propagation = Propagation.REQUIRES_NEW)。
                        // 由于Spring 事务基于代理模式，同一类内部的方法调用（自调用）不会触发代理拦截，
                        // 导致reload()的REQUIRES_NEW事务属性失效，可能引发缓存刷新与数据库数据不一致。
                        DictManagerImpl currentProxy = (DictManagerImpl) AopContext.currentProxy();
                        currentProxy.reload();
                    }
                });
    }

    @Transactional
    @Override
    public void onStartLoad() {
        try{
            log.info("加载字典管理类");
            reload();
        }catch (Exception e){
            log.warn("字典类管理加载异常",e);
        }
    }

    @Override
    public long lastUpdate() {
        return lastUpdate;
    }

    @Override
    public Map<String, Dictionary> findAll() {
        return new HashMap<>(this.dicts);
    }

    @Autowired
    public void setDictionaryService(DictService dictionaryService) {
        this.dictionaryService = dictionaryService;
    }
}
