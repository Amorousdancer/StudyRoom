package com.example.studyroom.service;

import com.example.studyroom.entity.Order;
import com.example.studyroom.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单服务类（仅查询）
 * 写操作由 SeatReservationService 处理
 */
@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;

    public Order getOrderById(Long id) {
        return orderMapper.selectById(id);
    }

    public Order getOrderByNumber(String orderNumber) {
        return orderMapper.selectByOrderNumber(orderNumber);
    }

    public List<Order> getUserOrders(Long userId) {
        return orderMapper.selectByUserIdWithSeat(userId);
    }

    public Order getCurrentOrder(Long userId) {
        return orderMapper.selectCurrentOrderByUserId(userId);
    }

    public List<Order> getAllOrders() {
        return orderMapper.selectAll();
    }

    public List<Order> getOrdersByPage(int page, int size) {
        int offset = (page - 1) * size;
        return orderMapper.selectByPage(offset, size);
    }

    public int getOrderCount() {
        return orderMapper.count();
    }

    public List<Order> getOrdersByStatus(Integer status) {
        return orderMapper.selectByStatus(status);
    }

    public List<Order> getExpiredOrders() {
        return orderMapper.selectExpiredOrders(LocalDateTime.now());
    }
}
