package com.yikai.cloudbrocade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yikai.cloudbrocade.entity.TicketOrder;
import java.util.List;

public interface TicketOrderService extends IService<TicketOrder> {
    /**
     * 创建门票订单
     */
    TicketOrder createOrder(TicketOrder order);

    /**
     * 支付订单
     */
    boolean payOrder(Long orderId);

    /**
     * 取消订单
     */
    boolean cancelOrder(Long orderId);

    /**
     * 退款
     */
    boolean refundOrder(Long orderId);

    /**
     * 获取用户订单列表
     */
    List<TicketOrder> getUserOrders(Long userId);

    /**
     * 获取所有订单列表（后台）
     */
    List<TicketOrder> getAllOrders();

    /**
     * 获取订单详情
     */
    TicketOrder getOrderDetail(Long orderId);
}
