package com.hubu.service;

import com.hubu.entity.Menu;

import java.util.List;

/**
 * @author : fengx
 * @since : 2019/4/10 10:11
 *
 * @version 1.0
 */
public interface MenuManage {


    /** 产业信息 */
    Integer INDUSTRY_OPINION_ID = 3;

    /** 产业预警 */
    Integer INDUSTRY_WARNING_ID = 5;

    /** 企业评级*/
    Integer COMPANY_RATE_ID = 7;

    /** 产业库 */
    Integer INDUSTRY_DB_ID = 9;

    /** 行业报告 */
    Integer REPORT_ID = 11 ;



    Menu get(Integer id);

    Menu get(String name,Integer pid);

    List<Menu> findTop1LevelMenus();

    List<Menu> findAll();

    boolean update(Menu menu);

    @SuppressWarnings("unused")
    boolean updateBatch(List<Menu> menus);

    boolean save(Menu menu);
    @SuppressWarnings("unused")
    boolean saveBatch(List<Menu> menus);

    boolean delete(String id);

    void reload();
}
