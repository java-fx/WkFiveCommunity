package com.hubu.service;


import com.hubu.entity.Dictionary;

import java.util.List;
import java.util.Map;

/**
 * Created by dev on 17-8-21.
 */
public interface DictManager {

    void reload();

    Dictionary get(String id);

    Dictionary lookUpByCode(String type, String code);

    void add(Dictionary dict);

    void update(Dictionary dict);

    long lastUpdate();

    Map<String, Dictionary> findAll();

    List<Dictionary> lookupByName(String type, String name);

    @SuppressWarnings("unused")
    List<Dictionary> lookupByName(String name);

}
