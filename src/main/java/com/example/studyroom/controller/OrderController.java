package com.example.studyroom.controller;

import com.example.studyroom.entity.Order;
import com.example.studyroom.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单控制器（仅查询）
 * 写操作（预约/开始/结束）由 SeatReservationController 处理
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 根据ID查询订单
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getOrderById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Order order = orderService.getOrderById(id);
            if (order != null) {
                response.put("success", true);
                response.put("message", "查询成功");
                response.put("data", order);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "订单不存在");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 根据订单号查询订单
     */
    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<Map<String, Object>> getOrderByNumber(@PathVariable String orderNumber) {
        Map<String, Object> response = new HashMap<>();
        try {
            Order order = orderService.getOrderByNumber(orderNumber);
            if (order != null) {
                response.put("success", true);
                response.put("message", "查询成功");
                response.put("data", order);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "订单不存在");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 查询用户的所有订单
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserOrders(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Order> orders = orderService.getUserOrders(userId);
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", orders);
            response.put("total", orders.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 查询用户当前正在使用的订单
     */
    @GetMapping("/user/{userId}/current")
    public ResponseEntity<Map<String, Object>> getCurrentOrder(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Order order = orderService.getCurrentOrder(userId);
            response.put("success", true);
            response.put("data", order);
            if (order != null) {
                response.put("message", "查询成功");
            } else {
                response.put("message", "用户当前没有正在使用的订单");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 查询所有订单
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllOrders() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Order> orders = orderService.getAllOrders();
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", orders);
            response.put("total", orders.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 分页查询订单
     */
    @GetMapping("/page")
    public ResponseEntity<Map<String, Object>> getOrdersByPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Order> orders = orderService.getOrdersByPage(page, size);
            int total = orderService.getOrderCount();
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", orders);
            response.put("total", total);
            response.put("page", page);
            response.put("size", size);
            response.put("totalPages", (total + size - 1) / size);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 根据状态查询订单
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<Map<String, Object>> getOrdersByStatus(@PathVariable Integer status) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Order> orders = orderService.getOrdersByStatus(status);
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", orders);
            response.put("total", orders.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 查询过期的订单
     */
    @GetMapping("/expired")
    public ResponseEntity<Map<String, Object>> getExpiredOrders() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Order> orders = orderService.getExpiredOrders();
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", orders);
            response.put("total", orders.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
