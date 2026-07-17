package com.yikai.cloudbrocade.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
@RequestMapping("/api/ticket/admin")
@Tag(name = "门票后台管理")
public class TicketAdminController {

    @Autowired
    private TicketTypeService ticketTypeService;

    @Autowired
    private TicketSessionService ticketSessionService;

    @Autowired
    private TicketStockService ticketStockService;

    @Autowired
    private TicketOrderService ticketOrderService;

    // ==================== 票种管理 ====================

    @GetMapping("/types")
    @Operation(summary = "获取票种列表")
    public Map<String, Object> getTicketTypes() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<TicketType> list = ticketTypeService.list();
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/types")
    @Operation(summary = "添加票种")
    public Map<String, Object> addTicketType(@RequestBody TicketType ticketType) {
        Map<String, Object> result = new HashMap<>();
        try {
            ticketType.setStatus(1);
            boolean success = ticketTypeService.save(ticketType);
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "添加成功" : "添加失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "添加失败: " + e.getMessage());
        }
        return result;
    }

    @PutMapping("/types")
    @Operation(summary = "更新票种")
    public Map<String, Object> updateTicketType(@RequestBody TicketType ticketType) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = ticketTypeService.updateById(ticketType);
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "更新成功" : "更新失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "更新失败: " + e.getMessage());
        }
        return result;
    }

    @DeleteMapping("/types/{id}")
    @Operation(summary = "删除票种")
    public Map<String, Object> deleteTicketType(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = ticketTypeService.removeById(id);
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "删除成功" : "删除失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 场次管理 ====================

    @GetMapping("/sessions")
    @Operation(summary = "获取场次列表")
    public Map<String, Object> getTicketSessions() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<TicketSession> list = ticketSessionService.list();
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/sessions")
    @Operation(summary = "添加场次")
    public Map<String, Object> addTicketSession(@RequestBody TicketSession ticketSession) {
        Map<String, Object> result = new HashMap<>();
        try {
            ticketSession.setStatus(1);
            boolean success = ticketSessionService.save(ticketSession);
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "添加成功" : "添加失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "添加失败: " + e.getMessage());
        }
        return result;
    }

    @PutMapping("/sessions")
    @Operation(summary = "更新场次")
    public Map<String, Object> updateTicketSession(@RequestBody TicketSession ticketSession) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = ticketSessionService.updateById(ticketSession);
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "更新成功" : "更新失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "更新失败: " + e.getMessage());
        }
        return result;
    }

    @DeleteMapping("/sessions/{id}")
    @Operation(summary = "删除场次")
    public Map<String, Object> deleteTicketSession(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = ticketSessionService.removeById(id);
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "删除成功" : "删除失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 库存管理 ====================

    @GetMapping("/stock")
    @Operation(summary = "获取库存列表")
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
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/stock/init")
    @Operation(summary = "初始化库存")
    public Map<String, Object> initStock(@RequestParam(defaultValue = "30") Integer days) {
        Map<String, Object> result = new HashMap<>();
        try {
            ticketStockService.initFutureStock(days);
            result.put("code", 200);
            result.put("message", "初始化成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "初始化失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/stock/set")
    @Operation(summary = "设置场次库存")
    public Map<String, Object> setStock(@RequestParam String visitDate,
                                         @RequestParam Long sessionId,
                                         @RequestParam Integer quota) {
        Map<String, Object> result = new HashMap<>();
        try {
            LocalDate date = LocalDate.parse(visitDate);
            boolean success = ticketStockService.setStock(date, sessionId, quota);
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "设置成功" : "设置失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "设置失败: " + e.getMessage());
        }
        return result;
    }

    // ==================== 订单管理 ====================

    @GetMapping("/orders")
    @Operation(summary = "获取订单列表")
    public Map<String, Object> getOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String search) {
        Map<String, Object> result = new HashMap<>();
        try {
            LambdaQueryWrapper<TicketOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.orderByDesc(TicketOrder::getCreateTime);

            if (status != null && !status.isEmpty()) {
                wrapper.eq(TicketOrder::getStatus, status);
            }
            if (date != null && !date.isEmpty()) {
                wrapper.eq(TicketOrder::getVisitDate, LocalDate.parse(date));
            }
            if (search != null && !search.isEmpty()) {
                wrapper.and(w -> w.like(TicketOrder::getOrderNo, search)
                        .or().like(TicketOrder::getVisitorPhone, search));
            }

            List<TicketOrder> list = ticketOrderService.list(wrapper);
            // 填充关联信息
            for (TicketOrder order : list) {
                TicketSession session = ticketSessionService.getById(order.getSessionId());
                TicketType type = ticketTypeService.getById(order.getTicketTypeId());
                if (session != null) {
                    order.setSessionName(session.getName());
                }
                if (type != null) {
                    order.setTicketTypeName(type.getName());
                }
                order.setStatusText(getStatusText(order.getStatus()));
            }
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", list);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/orders/{id}")
    @Operation(summary = "获取订单详情")
    public Map<String, Object> getOrderDetail(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            TicketOrder order = ticketOrderService.getById(id);
            if (order != null) {
                TicketSession session = ticketSessionService.getById(order.getSessionId());
                TicketType type = ticketTypeService.getById(order.getTicketTypeId());
                if (session != null) {
                    order.setSessionName(session.getName());
                }
                if (type != null) {
                    order.setTicketTypeName(type.getName());
                }
                order.setStatusText(getStatusText(order.getStatus()));
            }
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", order);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/orders/{id}/refund")
    @Operation(summary = "退款")
    public Map<String, Object> refundOrder(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = ticketOrderService.refundOrder(id);
            result.put("code", success ? 200 : 500);
            result.put("message", success ? "退款成功" : "退款失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "退款失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/orders/stats")
    @Operation(summary = "获取订单统计")
    public Map<String, Object> getOrderStats() {
        Map<String, Object> result = new HashMap<>();
        try {
            LocalDate today = LocalDate.now();

            // 今日订单数
            long todayCount = ticketOrderService.count(new LambdaQueryWrapper<TicketOrder>()
                    .eq(TicketOrder::getVisitDate, today));

            // 待支付数
            long pendingCount = ticketOrderService.count(new LambdaQueryWrapper<TicketOrder>()
                    .eq(TicketOrder::getStatus, "pending"));

            // 已支付数
            long paidCount = ticketOrderService.count(new LambdaQueryWrapper<TicketOrder>()
                    .eq(TicketOrder::getStatus, "paid"));

            // 今日收入
            List<TicketOrder> todayPaidOrders = ticketOrderService.list(new LambdaQueryWrapper<TicketOrder>()
                    .eq(TicketOrder::getVisitDate, today)
                    .eq(TicketOrder::getStatus, "paid"));
            double todayIncome = todayPaidOrders.stream()
                    .mapToDouble(o -> o.getTotalAmount() != null ? o.getTotalAmount().doubleValue() : 0)
                    .sum();

            Map<String, Object> stats = new HashMap<>();
            stats.put("todayCount", todayCount);
            stats.put("pendingCount", pendingCount);
            stats.put("paidCount", paidCount);
            stats.put("todayIncome", todayIncome);

            result.put("code", 200);
            result.put("message", "success");
            result.put("data", stats);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", "获取失败: " + e.getMessage());
        }
        return result;
    }

    private String getStatusText(String status) {
        switch (status) {
            case "pending": return "待支付";
            case "paid": return "已支付";
            case "cancelled": return "已取消";
            case "refunded": return "已退款";
            default: return status;
        }
    }
}
