package com.hubu.controller;

import com.hubu.model.DSResponse;
import com.hubu.model.Status;
import com.hubu.service.DictManager;
import com.hubu.service.MenuManage;
import com.hubu.util.AppContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author : fengx
 * @since : 2019/3/4 08:47
 *  刷新缓存
 * @version 1.0
 */
@RequestMapping("/admin/cache")
@RestController
@Slf4j
public class CacheLoaderController {


    @RequestMapping("/reload/menus")
    public DSResponse reloadProject(){
        DSResponse response = new DSResponse(Status.SUCCESS);
       try {
           MenuManage manage = AppContext.getBean(MenuManage.class);
           manage.reload();
           response.setMessage("menus cache reload success");
       }catch (Exception e){
           response.setMessage("menus cache reload failed");
       }

       return response;
    }




    @RequestMapping("/reload/dict")
    public DSResponse dict(){
        DSResponse response = new DSResponse(Status.SUCCESS);
        try {
            DictManager manager = AppContext.getBean(DictManager.class);
            manager.reload();
            response.setMessage("report cache reload success");
        }catch (Exception e){
            response.setMessage("report cache reload failed");
        }
        return response;
    }

}
