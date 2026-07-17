package com.yikai.cloudbrocade.controller;

import com.yikai.cloudbrocade.entity.TicketOrder;
import com.yikai.cloudbrocade.entity.TicketSession;
import com.yikai.cloudbrocade.entity.TicketStock;
import com.yikai.cloudbrocade.entity.TicketType;
import com.yikai.cloudbrocade.service.TicketOrderService;
import com.yikai.cloudbrocade.service.TicketSessionService;
import com.yikai.cloudbrocade.service.TicketStockService;
import com.yikai.cloudbrocade.service.TicketTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ticket")
@Tag(name = "门票购票")
public class TicketController {

    @Autowired
    private TicketTypeService ticketTypeService;

    @Autowired
    private TicketSessionService ticketSessionService;

    @Autowired
    private TicketStockService ticketStockService;

    @Autowired
    private TicketOrderService ticketOrderService;

    @GetMapping("/types")
    @Operation(summary = "获取票种列表")
    public Map<String, Object> getTicketTypes() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<TicketType> list = ticketTypeService.getActiveList();
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "获取票种失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/sessions")
    @Operation(summary = "获取场次列表")
    public Map<String, Object> getTicketSessions() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<TicketSession> list = ticketSessionService.getActiveList();
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "获取场次失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/stock")
    @Operation(summary = "获取指定日期库存")
    public Map<String, Object> getStock(@RequestParam String visitDate) {
        Map<String, Object> result = new HashMap<>();
        try {
            LocalDate date = LocalDate.parse(visitDate);
            List<TicketStock> list = ticketStockService.getStockByDate(date);
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "获取库存失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/order/create")
    @Operation(summary = "创建门票订单")
    public Map<String, Object> createOrder(@RequestBody TicketOrder order) {
        Map<String, Object> result = new HashMap<>();
        try {
            TicketOrder createdOrder = ticketOrderService.createOrder(order);
            result.put("code", 200);
            result.put("message", "订单创建成功");
            result.put("data", createdOrder);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "订单创建失败: " + e.getMessage());
        }
        return result;
    }

    @PutMapping("/order/pay/{id}")
    @Operation(summary = "支付订单")
    public Map<String, Object> payOrder(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = ticketOrderService.payOrder(id);
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "支付成功" : "支付失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "支付失败: " + e.getMessage());
        }
        return result;
    }

    @PutMapping("/order/cancel/{id}")
    @Operation(summary = "取消订单")
    public Map<String, Object> cancelOrder(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = ticketOrderService.cancelOrder(id);
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "订单已取消" : "取消失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "取消失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/order/my/{userId}")
    @Operation(summary = "获取用户订单列表")
    public Map<String, Object> getUserOrders(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<TicketOrder> list = ticketOrderService.getUserOrders(userId);
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "获取订单失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/order/{id}")
    @Operation(summary = "获取订单详情")
    public Map<String, Object> getOrderDetail(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            TicketOrder order = ticketOrderService.getOrderDetail(id);
            if (order != null) {
                result.put("code", 200);
                result.put("message", "success");
                result.put("data", order);
            } else {
                result.put("code", 404);
                result.put("message", "订单不存在");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "获取订单失败: " + e.getMessage());
        }
        return result;
    }
}
