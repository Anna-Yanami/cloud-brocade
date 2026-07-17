package com.yikai.cloudbrocade.controller;

import com.yikai.cloudbrocade.entity.UserProfile;
import com.yikai.cloudbrocade.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user/profile")
@Tag(name = "用户个人信息管理")
public class UserProfileController {

    @Autowired
    private UserProfileService userProfileService;

    @GetMapping("/list")
    @Operation(summary = "获取个人信息列表")
    public Map<String, Object> list(@RequestParam Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<UserProfile> list = userProfileService.listByUserId(userId);
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取个人信息详情")
    public Map<String, Object> getById(@PathVariable Long id, @RequestParam Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            UserProfile profile = userProfileService.getById(id);
            if (profile != null && profile.getUserId().equals(userId)) {
                result.put("code", 200);
                result.put("message", "success");
                result.put("data", profile);
            } else {
                result.put("code", 404);
                result.put("message", "未找到该信息");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping
    @Operation(summary = "新增个人信息")
    public Map<String, Object> add(@RequestBody UserProfile profile) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 校验必填项
            if (profile.getName() == null || profile.getName().trim().isEmpty()) {
                result.put("code", 400);
                result.put("message", "姓名不能为空");
                return result;
            }
            if (profile.getPhone() == null || profile.getPhone().trim().isEmpty()) {
                result.put("code", 400);
                result.put("message", "手机号不能为空");
                return result;
            }
            // 校验手机号格式
            if (!profile.getPhone().matches("^1[3-9]\\d{9}$")) {
                result.put("code", 400);
                result.put("message", "手机号格式不正确");
                return result;
            }
            // 校验身份证格式（如果填写了）
            if (profile.getIdCard() != null && !profile.getIdCard().trim().isEmpty()) {
                if (!profile.getIdCard().matches("^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$")) {
                    result.put("code", 400);
                    result.put("message", "身份证号格式不正确");
                    return result;
                }
            }

            UserProfile saved = userProfileService.addProfile(profile);
            result.put("code", 200);
            result.put("message", "添加成功");
            result.put("data", saved);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "添加失败: " + e.getMessage());
        }
        return result;
    }

    @PutMapping
    @Operation(summary = "更新个人信息")
    public Map<String, Object> update(@RequestBody UserProfile profile) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 校验必填项
            if (profile.getName() == null || profile.getName().trim().isEmpty()) {
                result.put("code", 400);
                result.put("message", "姓名不能为空");
                return result;
            }
            if (profile.getPhone() == null || profile.getPhone().trim().isEmpty()) {
                result.put("code", 400);
                result.put("message", "手机号不能为空");
                return result;
            }
            // 校验手机号格式
            if (!profile.getPhone().matches("^1[3-9]\\d{9}$")) {
                result.put("code", 400);
                result.put("message", "手机号格式不正确");
                return result;
            }
            // 校验身份证格式（如果填写了）
            if (profile.getIdCard() != null && !profile.getIdCard().trim().isEmpty()) {
                if (!profile.getIdCard().matches("^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$")) {
                    result.put("code", 400);
                    result.put("message", "身份证号格式不正确");
                    return result;
                }
            }

            boolean success = userProfileService.updateProfile(profile);
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "更新成功" : "更新失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "更新失败: " + e.getMessage());
        }
        return result;
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除个人信息")
    public Map<String, Object> delete(@PathVariable Long id, @RequestParam Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = userProfileService.deleteProfile(id, userId);
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "删除成功" : "删除失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }

    @PutMapping("/default/{id}")
    @Operation(summary = "设为默认")
    public Map<String, Object> setDefault(@PathVariable Long id, @RequestParam Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = userProfileService.setDefault(id, userId);
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "设置成功" : "设置失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "设置失败: " + e.getMessage());
        }
        return result;
    }

}
