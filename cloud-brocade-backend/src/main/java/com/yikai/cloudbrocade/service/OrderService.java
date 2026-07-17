package com.yikai.cloudbrocade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yikai.cloudbrocade.entity.Order;
import java.util.List;

public interface OrderService extends IService<Order> {

    /**
     * 创建订单
     */
    Order createOrder(Order order);

    /**
     * 根据用户ID查询订单列表
     */
    List<Order> getOrdersByUserId(Long userId);

    /**
     * 根据订单号查询订单
     */
    Order getOrderByOrderNo(String orderNo);

    /**
     * 更新订单状态
     */
    boolean updateOrderStatus(Long orderId, String status);

    /**
     * 获取所有订单列表（管理后台用）
     */
    List<Order> getAllOrders();

    /**
     * 获取订单详情（包含订单项）
     */
    Order getOrderDetail(Long orderId);
}
