package com.yikai.cloudbrocade.controller;

import com.yikai.cloudbrocade.entity.Banner;
import com.yikai.cloudbrocade.service.BannerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/banner")
@Tag(name = "轮播图管理")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    @GetMapping("/list")
    @Operation(summary = "获取轮播图列表")
    public Map<String, Object> getBannerList() {
        Map<String, Object> result = new HashMap<>();
        List<Banner> list = bannerService.list();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", list);
        return result;
    }

    @GetMapping("/active")
    @Operation(summary = "获取显示中的轮播图")
    public Map<String, Object> getActiveBanners() {
        Map<String, Object> result = new HashMap<>();
        List<Banner> list = bannerService.getActiveBanners();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", list);
        return result;
    }

    @PostMapping("/add")
    @Operation(summary = "添加轮播图")
    public Map<String, Object> addBanner(@RequestBody Banner banner) {
        Map<String, Object> result = new HashMap<>();
        if (banner.getSortOrder() == null) {
            banner.setSortOrder(0);
        }
        if (banner.getStatus() == null) {
            banner.setStatus(1);
        }
        boolean success = bannerService.save(banner);
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "添加成功" : "添加失败");
        if (success) {
            result.put("data", banner);
        }
        return result;
    }

    @PutMapping("/update")
    @Operation(summary = "更新轮播图")
    public Map<String, Object> updateBanner(@RequestBody Banner banner) {
        Map<String, Object> result = new HashMap<>();
        boolean success = bannerService.updateById(banner);
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "更新成功" : "更新失败");
        return result;
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除轮播图")
    public Map<String, Object> deleteBanner(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        boolean success = bannerService.removeById(id);
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "删除成功" : "删除失败");
        return result;
    }
}
