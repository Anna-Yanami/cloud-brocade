package com.yikai.cloudbrocade.controller;

import com.yikai.cloudbrocade.entity.Order;
import com.yikai.cloudbrocade.entity.OrderItem;
import com.yikai.cloudbrocade.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
@Tag(name = "订单管理")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/create")
    @Operation(summary = "创建订单")
    public Map<String, Object> createOrder(@RequestBody Order order) {
        Map<String, Object> result = new HashMap<>();
        try {
            Order createdOrder = orderService.createOrder(order);
            result.put("code", 200);
            result.put("message", "订单创建成功");
            result.put("data", createdOrder);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "订单创建失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/list/{userId}")
    @Operation(summary = "获取用户订单列表")
    public Map<String, Object> getUserOrders(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Order> orders = orderService.getOrdersByUserId(userId);
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", orders);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "查询失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "获取订单详情")
    public Map<String, Object> getOrderDetail(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        Order order = orderService.getOrderDetail(id);
        if (order != null) {
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", order);
        } else {
            result.put("code", 404);
            result.put("message", "订单不存在");
        }
        return result;
    }

    @PutMapping("/status")
    @Operation(summary = "更新订单状态")
    public Map<String, Object> updateOrderStatus(@RequestParam Long orderId, @RequestParam String status) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = orderService.updateOrderStatus(orderId, status);
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "状态更新成功" : "状态更新失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "更新失败: " + e.getMessage());
        }
        return result;
    }

    @PutMapping("/pay/{orderId}")
    @Operation(summary = "支付订单")
    public Map<String, Object> payOrder(@PathVariable Long orderId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = orderService.updateOrderStatus(orderId, "paid");
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "支付成功" : "支付失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "支付失败: " + e.getMessage());
        }
        return result;
    }

    @PutMapping("/cancel/{orderId}")
    @Operation(summary = "取消订单")
    public Map<String, Object> cancelOrder(@PathVariable Long orderId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = orderService.updateOrderStatus(orderId, "cancelled");
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "订单已取消" : "取消失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "取消失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/all")
    @Operation(summary = "获取所有订单列表（管理后台）")
    public Map<String, Object> getAllOrders() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Order> orders = orderService.getAllOrders();
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", orders);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "查询失败: " + e.getMessage());
        }
        return result;
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除订单")
    public Map<String, Object> deleteOrder(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = orderService.removeById(id);
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "删除成功" : "删除失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }
}
