package com.yikai.cloudbrocade.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yikai.cloudbrocade.entity.Order;
import com.yikai.cloudbrocade.entity.OrderItem;
import com.yikai.cloudbrocade.mapper.OrderMapper;
import com.yikai.cloudbrocade.mapper.OrderItemMapper;
import com.yikai.cloudbrocade.service.OrderService;
import com.yikai.cloudbrocade.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private ProductService productService;

    @Override
    @Transactional
    public Order createOrder(Order order) {
        // 生成订单号
        String orderNo = "YJ" + System.currentTimeMillis();
        order.setOrderNo(orderNo);
        order.setStatus("pending");
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        // 保存订单
        this.save(order);

        // 保存订单详情
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            for (OrderItem item : order.getOrderItems()) {
                item.setOrderId(order.getId());
                item.setCreateTime(LocalDateTime.now());
                orderItemMapper.insert(item);

                // 扣减库存
                productService.updateStock(item.getProductId(), -item.getQuantity());
            }
        }

        return order;
    }

    @Override
    public List<Order> getOrdersByUserId(Long userId) {
        List<Order> orders = lambdaQuery()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreateTime)
                .list();

        // 查询每个订单的详情
        for (Order order : orders) {
            List<OrderItem> items = orderItemMapper.selectByOrderId(order.getId());
            order.setOrderItems(items);
        }

        return orders;
    }

    @Override
    public Order getOrderByOrderNo(String orderNo) {
        Order order = lambdaQuery()
                .eq(Order::getOrderNo, orderNo)
                .one();

        if (order != null) {
            List<OrderItem> items = orderItemMapper.selectByOrderId(order.getId());
            order.setOrderItems(items);
        }

        return order;
    }

    @Override
    @Transactional
    public boolean updateOrderStatus(Long orderId, String status) {
        Order order = this.getById(orderId);
        if (order == null) {
            return false;
        }

        order.setStatus(status);
        order.setUpdateTime(LocalDateTime.now());

        // 如果取消订单，恢复库存
        if ("cancelled".equals(status) && !"cancelled".equals(order.getStatus())) {
            List<OrderItem> items = orderItemMapper.selectByOrderId(orderId);
            for (OrderItem item : items) {
                productService.updateStock(item.getProductId(), item.getQuantity());
            }
        }

        return this.updateById(order);
    }

    @Override
    public List<Order> getAllOrders() {
        List<Order> orders = orderMapper.selectOrderListWithUser();

        // 查询每个订单的详情
        for (Order order : orders) {
            List<OrderItem> items = orderItemMapper.selectByOrderId(order.getId());
            order.setOrderItems(items);
        }

        return orders;
    }

    @Override
    public Order getOrderDetail(Long orderId) {
        Order order = this.getById(orderId);
        if (order != null) {
            List<OrderItem> items = orderItemMapper.selectByOrderId(orderId);
            order.setOrderItems(items);
        }
        return order;
    }
}
