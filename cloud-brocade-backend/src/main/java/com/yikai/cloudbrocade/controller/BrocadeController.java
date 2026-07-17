package com.yikai.cloudbrocade.controller;

import com.yikai.cloudbrocade.entity.Brocade;
import com.yikai.cloudbrocade.service.BrocadeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/brocade")
@Tag(name = "云锦图鉴")
public class BrocadeController {

    @Autowired
    private BrocadeService brocadeService;

    @GetMapping("/list")
    @Operation(summary = "获取云锦图鉴列表")
    public Map<String, Object> getBrocadeList(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String keyword) {
        Map<String, Object> result = new HashMap<>();
        List<Brocade> list = brocadeService.getBrocadeList(category, tag, keyword);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", list);
        return result;
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取云锦详情")
    public Map<String, Object> getBrocadeDetail(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        Brocade brocade = brocadeService.getBrocadeDetail(id);
        if (brocade != null) {
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", brocade);
        } else {
            result.put("code", 404);
            result.put("message", "云锦不存在");
        }
        return result;
    }

    @PostMapping("/add")
    @Operation(summary = "添加云锦")
    public Map<String, Object> addBrocade(@RequestBody Brocade brocade) {
        Map<String, Object> result = new HashMap<>();
        brocade.setStatus(1);
        boolean success = brocadeService.save(brocade);
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "添加成功" : "添加失败");
        return result;
    }

    @PutMapping("/update")
    @Operation(summary = "更新云锦")
    public Map<String, Object> updateBrocade(@RequestBody Brocade brocade) {
        Map<String, Object> result = new HashMap<>();
        boolean success = brocadeService.updateById(brocade);
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "更新成功" : "更新失败");
        return result;
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除云锦")
    public Map<String, Object> deleteBrocade(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        boolean success = brocadeService.removeById(id);
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "删除成功" : "删除失败");
        return result;
    }
}