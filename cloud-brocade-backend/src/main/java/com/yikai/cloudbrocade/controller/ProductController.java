package com.yikai.cloudbrocade.controller;

import com.yikai.cloudbrocade.entity.Product;
import com.yikai.cloudbrocade.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/product")
@Tag(name = "商品管理")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/list")
    @Operation(summary = "获取商品列表")
    public Map<String, Object> getProductList(@RequestParam(required = false) String category) {
        Map<String, Object> result = new HashMap<>();
        List<Product> list = productService.getProductList(category);
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", list);
        return result;
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取商品详情")
    public Map<String, Object> getProductDetail(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        Product product = productService.getProductDetail(id);
        if (product != null) {
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", product);
        } else {
            result.put("code", 404);
            result.put("message", "商品不存在");
        }
        return result;
    }

    @PostMapping("/add")
    @Operation(summary = "添加商品")
    public Map<String, Object> addProduct(@RequestBody Product product) {
        Map<String, Object> result = new HashMap<>();
        product.setStatus(1);
        boolean success = productService.save(product);
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "添加成功" : "添加失败");
        return result;
    }

    @PutMapping("/update")
    @Operation(summary = "更新商品")
    public Map<String, Object> updateProduct(@RequestBody Product product) {
        Map<String, Object> result = new HashMap<>();
        boolean success = productService.updateById(product);
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "更新成功" : "更新失败");
        return result;
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品")
    public Map<String, Object> deleteProduct(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        boolean success = productService.removeById(id);
        result.put("code", success ? 200 : 500);
        result.put("message", success ? "删除成功" : "删除失败");
        return result;
    }
}