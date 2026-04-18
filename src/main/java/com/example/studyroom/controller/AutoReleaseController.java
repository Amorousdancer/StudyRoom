package com.example.studyroom.controller;

import com.example.studyroom.entity.Order;
import com.example.studyroom.mapper.OrderMapper;
import com.example.studyroom.security.UserPrincipal;
import com.example.studyroom.service.AutoReleaseService;
import com.example.studyroom.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 自动释放控制器
 */
@RestController
@RequestMapping("/api/auto-release")
public class AutoReleaseController {

    @Autowired
    private AutoReleaseService autoReleaseService;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 手动触发过期订单处理
     * @return 处理结果
     */
    @PostMapping("/process-expired")
    public ResponseEntity<Map<String, Object>> processExpiredOrders(
            @AuthenticationPrincipal UserPrincipal currentUser,
            HttpServletRequest httpRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            AutoReleaseService.AutoReleaseResult result = autoReleaseService.processExpiredOrdersManually();

            operationLogService.log(currentUser.getId(), "处理过期订单",
                "手动处理过期订单: " + result.getMessage(), httpRequest);

            response.put("success", result.isSuccess());
            response.put("message", result.getMessage());
            response.put("processedCount", result.getProcessedCount());
            response.put("timestamp", LocalDateTime.now());

            if (result.isSuccess()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "处理失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 查询过期订单
     * @return 过期订单列表
     */
    @GetMapping("/expired-orders")
    public ResponseEntity<Map<String, Object>> getExpiredOrders() {
        Map<String, Object> response = new HashMap<>();
        try {
            LocalDateTime currentTime = LocalDateTime.now();
            List<Order> expiredOrders = orderMapper.selectExpiredOrders(currentTime);
            
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", expiredOrders);
            response.put("total", expiredOrders.size());
            response.put("currentTime", currentTime);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 检查指定订单是否过期
     * @param orderId 订单ID
     * @return 检查结果
     */
    @GetMapping("/check-expired/{orderId}")
    public ResponseEntity<Map<String, Object>> checkOrderExpired(@PathVariable Long orderId) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean isExpired = autoReleaseService.isOrderExpired(orderId);
            
            response.put("success", true);
            response.put("message", "检查完成");
            response.put("orderId", orderId);
            response.put("isExpired", isExpired);
            response.put("checkTime", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "检查失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取即将过期的订单
     * @return 即将过期的订单列表
     */
    @GetMapping("/expiring-soon")
    public ResponseEntity<Map<String, Object>> getOrdersExpiringSoon() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Order> expiringOrders = autoReleaseService.getOrdersExpiringSoon();
            
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", expiringOrders);
            response.put("total", expiringOrders.size());
            response.put("checkTime", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取自动释放统计信息
     * @return 统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getAutoReleaseStatistics() {
        Map<String, Object> response = new HashMap<>();
        try {
            // 查询各种状态的订单数量
            List<Order> expiredOrders = orderMapper.selectExpiredOrders(LocalDateTime.now());
            List<Order> activeOrders = orderMapper.selectByStatus(1); // 已支付
            List<Order> usingOrders = orderMapper.selectByStatus(2); // 使用中
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("expiredOrders", expiredOrders.size());
            statistics.put("activeOrders", activeOrders.size());
            statistics.put("usingOrders", usingOrders.size());
            statistics.put("totalActiveOrders", activeOrders.size() + usingOrders.size());
            
            response.put("success", true);
            response.put("message", "统计信息获取成功");
            response.put("data", statistics);
            response.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取统计信息失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
