package com.yikai.cloudbrocade.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/brocades")
    public Map<String, Object> getBrocades() {
        try {
            List<Map<String, Object>> results = jdbcTemplate.queryForList("SELECT * FROM brocade");
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", results);
            return result;
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "error: " + e.getMessage());
            return result;
        }
    }

    @GetMapping("/articles")
    public Map<String, Object> getArticles() {
        try {
            List<Map<String, Object>> results = jdbcTemplate.queryForList("SELECT * FROM article");
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", results);
            return result;
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "error: " + e.getMessage());
            return result;
        }
    }
}