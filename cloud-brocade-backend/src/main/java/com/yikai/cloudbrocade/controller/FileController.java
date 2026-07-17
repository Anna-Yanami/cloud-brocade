package com.yikai.cloudbrocade.controller;

import com.yikai.cloudbrocade.service.OssService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/file")
@Tag(name = "文件上传")
public class FileController {

    @Value("${file.upload.dir:images}")
    private String uploadDir;

    @Autowired
    private OssService ossService;

    @PostMapping("/upload")
    @Operation(summary = "上传文件到OSS")
    public Map<String, Object> uploadFile(@RequestParam("file") MultipartFile file,
                                          @RequestParam(value = "dir", required = false) String dir) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (file.isEmpty()) {
                result.put("code", 400);
                result.put("message", "文件为空");
                return result;
            }

            // 使用指定目录或默认目录
            String targetDir = (dir != null && !dir.isEmpty()) ? dir : uploadDir;

            // 上传到OSS
            String fileUrl = ossService.uploadFile(file, targetDir);

            result.put("code", 200);
            result.put("message", "上传成功");
            result.put("data", fileUrl);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "上传失败: " + e.getMessage());
        }
        return result;
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除OSS文件")
    public Map<String, Object> deleteFile(@RequestParam("url") String fileUrl) {
        Map<String, Object> result = new HashMap<>();
        try {
            ossService.deleteFile(fileUrl);
            result.put("code", 200);
            result.put("message", "删除成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }
}