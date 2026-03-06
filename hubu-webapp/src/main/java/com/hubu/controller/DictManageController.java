package com.hubu.controller;

import com.hubu.entity.Dictionary;
import com.hubu.model.DSResponse;
import com.hubu.service.DictManager;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 字典管理测试控制器
 * 用于测试DictManager的各项功能
 */
@RestController
@RequestMapping("/api/dict")
@RequiredArgsConstructor
@Tag(name = "字典测试接口", description = "用于测试字典管理服务的各项功能")
public class DictManageController {

    private final DictManager dictManager;

    /**
     * 刷新字典缓存
     */
    @PostMapping("/reload")
    @Operation(summary = "刷新字典缓存", description = "重新加载字典数据到缓存")
    public DSResponse reloadDict() {
        try {
            dictManager.reload();
            return DSResponse.success("字典缓存刷新成功"+dictManager.lastUpdate());
        } catch (Exception e) {
            return DSResponse.failure("字典缓存刷新失败: " + e.getMessage());
        }
    }

    /**
     * 根据ID获取字典项
     */
    @GetMapping("/get/{id}")
    @Operation(summary = "根据ID获取字典项", description = "通过字典ID查询字典详情")
    public DSResponse getDictById(@PathVariable String id) {
        try {
            Dictionary dict = dictManager.get(id);
            if (dict != null) {
                return DSResponse.success("查询成功"+ dict);
            } else {
                return DSResponse.failure("未找到ID为" + id + "的字典项");
            }
        } catch (Exception e) {
            return DSResponse.failure("查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据类型和编码查询字典项
     */
    @GetMapping("/lookup")
    @Operation(summary = "根据类型和编码查询", description = "通过类型和编码查询字典项")
    public DSResponse lookupByCode(
            @RequestParam String type,
            @RequestParam String code) {
        try {
            Dictionary dict = dictManager.lookUpByCode(type, code);
            if (dict != null) {
                return DSResponse.success("查询成功"+dict);
            } else {
                return DSResponse.failure("未找到类型为" + type + "且编码为" + code + "的字典项");
            }
        } catch (Exception e) {
            return DSResponse.failure("查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据名称查询字典项
     */
    @GetMapping("/search")
    @Operation(summary = "根据名称搜索", description = "通过名称模糊查询字典项，可指定类型")
    public DSResponse searchByName(
            @RequestParam(required = false) String type,
            @RequestParam String name) {
        try {
            List<Dictionary> result;
            if (type != null && !type.isEmpty()) {
                result = dictManager.lookupByName(type, name);
            } else {
                result = dictManager.lookupByName(name);
            }
            return DSResponse.success("查询成功"+result);
        } catch (Exception e) {
            return DSResponse.failure("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有字典项
     */
    @GetMapping("/all")
    @Operation(summary = "获取所有字典项", description = "获取缓存中的所有字典项")
    public DSResponse getAllDicts() {
        DSResponse dsResponse = new DSResponse();
        try {
            Map<String, Dictionary> allDicts = dictManager.findAll();
            dsResponse.setData(allDicts);
            return dsResponse;
        } catch (Exception e) {
            return DSResponse.failure("查询失败: " + e.getMessage());
        }
    }

    /**
     * 添加字典项
     */
    @PostMapping("/add")
    @Operation(summary = "添加字典项", description = "新增字典项并刷新缓存")
    public DSResponse addDict(@RequestBody Dictionary dict) {
        try {
            dictManager.add(dict);
            return DSResponse.success("添加成功"+dict.getDid());
        } catch (Exception e) {
            return DSResponse.failure("添加失败: " + e.getMessage());
        }
    }

    /**
     * 更新字典项
     */
    @PutMapping("/update")
    @Operation(summary = "更新字典项", description = "更新字典项并刷新缓存")
    public DSResponse updateDict(@RequestBody Dictionary dict) {
        try {
            dictManager.update(dict);
            return DSResponse.success("更新成功"+dict.getDid());
        } catch (Exception e) {
            return DSResponse.failure("更新失败: " + e.getMessage());
        }
    }

    /**
     * 获取最后更新时间
     */
    @GetMapping("/last-update")
    @Operation(summary = "获取最后更新时间", description = "获取字典缓存最后更新时间戳")
    public DSResponse getLastUpdateTime() {
        try {
            long lastUpdate = dictManager.lastUpdate();
            return DSResponse.success("查询成功"+lastUpdate);
        } catch (Exception e) {
            return DSResponse.failure("查询失败: " + e.getMessage());
        }
    }
}