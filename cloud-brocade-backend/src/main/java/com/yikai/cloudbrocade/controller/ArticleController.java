package com.yikai.cloudbrocade.controller;

import com.yikai.cloudbrocade.entity.Article;
import com.yikai.cloudbrocade.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/article")
@Tag(name = "文章资讯")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @GetMapping("/list")
    @Operation(summary = "获取文章列表")
    public Map<String, Object> getArticleList(@RequestParam(required = false) String category) {
        Map<String, Object> result = new HashMap<>();
        List<Article> list = articleService.getArticleList(category);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", list);
        return result;
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取文章详情")
    public Map<String, Object> getArticleDetail(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        Article article = articleService.getArticleDetail(id);
        if (article != null) {
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", article);
        } else {
            result.put("code", 404);
            result.put("message", "文章不存在");
        }
        return result;
    }

    @PostMapping("/add")
    @Operation(summary = "添加文章")
    public Map<String, Object> addArticle(@RequestBody Article article) {
        Map<String, Object> result = new HashMap<>();
        article.setStatus(1);
        article.setViewCount(0);
        boolean success = articleService.save(article);
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "添加成功" : "添加失败");
        return result;
    }

    @PutMapping("/update")
    @Operation(summary = "更新文章")
    public Map<String, Object> updateArticle(@RequestBody Article article) {
        Map<String, Object> result = new HashMap<>();
        boolean success = articleService.updateById(article);
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "更新成功" : "更新失败");
        return result;
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除文章")
    public Map<String, Object> deleteArticle(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        boolean success = articleService.removeById(id);
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "删除成功" : "删除失败");
        return result;
    }
}