package com.yikai.cloudbrocade.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yikai.cloudbrocade.entity.TicketOrder;
import com.yikai.cloudbrocade.entity.TicketSession;
import com.yikai.cloudbrocade.entity.TicketType;
import com.yikai.cloudbrocade.mapper.TicketOrderMapper;
import com.yikai.cloudbrocade.service.TicketOrderService;
import com.yikai.cloudbrocade.service.TicketSessionService;
import com.yikai.cloudbrocade.service.TicketStockService;
import com.yikai.cloudbrocade.service.TicketTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TicketOrderServiceImpl extends ServiceImpl<TicketOrderMapper, TicketOrder> implements TicketOrderService {

    @Autowired
    private TicketStockService stockService;

    @Autowired
    private TicketSessionService sessionService;

    @Autowired
    private TicketTypeService typeService;

    @Override
    @Transactional
    public TicketOrder createOrder(TicketOrder order) {
        // 生成订单号
        String orderNo = "TK" + System.currentTimeMillis();
        order.setOrderNo(orderNo);
        order.setStatus("pending");

        // 生成核销码
        order.setQrCode(UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());

        // 计算金额
        TicketType ticketType = typeService.getById(order.getTicketTypeId());
        if (ticketType != null) {
            order.setTotalAmount(ticketType.getPrice().multiply(new java.math.BigDecimal(order.getQuantity())));
        }

        // 扣减库存（所有票种共享场次库存）
        boolean stockResult = stockService.deductStock(
            order.getVisitDate(),
            order.getSessionId(),
            order.getQuantity()
        );

        if (!stockResult) {
            throw new RuntimeException("库存不足");
        }

        save(order);
        return order;
    }

    @Override
    @Transactional
    public boolean payOrder(Long orderId) {
        TicketOrder order = getById(orderId);
        if (order == null || !"pending".equals(order.getStatus())) {
            return false;
        }

        order.setStatus("paid");
        order.setPayTime(LocalDateTime.now());
        return updateById(order);
    }

    @Override
    @Transactional
    public boolean cancelOrder(Long orderId) {
        TicketOrder order = getById(orderId);
        if (order == null || !"pending".equals(order.getStatus())) {
            return false;
        }

        // 恢复库存
        stockService.restoreStock(
            order.getVisitDate(),
            order.getSessionId(),
            order.getQuantity()
        );

        order.setStatus("cancelled");
        return updateById(order);
    }

    @Override
    @Transactional
    public boolean refundOrder(Long orderId) {
        TicketOrder order = getById(orderId);
        if (order == null || !"paid".equals(order.getStatus())) {
            return false;
        }

        // 恢复库存
        stockService.restoreStock(
            order.getVisitDate(),
            order.getSessionId(),
            order.getQuantity()
        );

        order.setStatus("refunded");
        order.setRefundTime(LocalDateTime.now());
        return updateById(order);
    }

    @Override
    public List<TicketOrder> getUserOrders(Long userId) {
        List<TicketOrder> orders = lambdaQuery()
            .eq(TicketOrder::getUserId, userId)
            .orderByDesc(TicketOrder::getCreateTime)
            .list();

        // 填充关联信息
        fillOrderInfo(orders);
        return orders;
    }

    @Override
    public List<TicketOrder> getAllOrders() {
        List<TicketOrder> orders = baseMapper.selectOrderListWithInfo();
        // 设置状态文本
        for (TicketOrder order : orders) {
            order.setStatusText(getStatusText(order.getStatus()));
        }
        return orders;
    }

    @Override
    public TicketOrder getOrderDetail(Long orderId) {
        TicketOrder order = getById(orderId);
        if (order != null) {
            // 填充场次和票种信息
            TicketSession session = sessionService.getById(order.getSessionId());
            TicketType type = typeService.getById(order.getTicketTypeId());
            if (session != null) {
                order.setSessionName(session.getName());
            }
            if (type != null) {
                order.setTicketTypeName(type.getName());
            }
            order.setStatusText(getStatusText(order.getStatus()));
        }
        return order;
    }

    private void fillOrderInfo(List<TicketOrder> orders) {
        for (TicketOrder order : orders) {
            TicketSession session = sessionService.getById(order.getSessionId());
            TicketType type = typeService.getById(order.getTicketTypeId());
            if (session != null) {
                order.setSessionName(session.getName());
            }
            if (type != null) {
                order.setTicketTypeName(type.getName());
            }
            order.setStatusText(getStatusText(order.getStatus()));
        }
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
