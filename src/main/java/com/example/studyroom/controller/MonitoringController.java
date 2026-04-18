package com.example.studyroom.controller;

import com.example.studyroom.service.MonitoringService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 监控控制器
 */
@RestController
@RequestMapping("/api/monitoring")
public class MonitoringController {

    @Autowired
    private MonitoringService monitoringService;

    /**
     * 获取实时座位状态概览
     * @return 座位状态统计
     */
    @GetMapping("/seats/overview")
    public ResponseEntity<Map<String, Object>> getRealTimeSeatOverview() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> overview = monitoringService.getRealTimeSeatOverview();
            
            response.put("success", true);
            response.put("message", "获取成功");
            response.put("data", overview);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取当前在线用户统计
     * @return 在线用户统计
     */
    @GetMapping("/users/online")
    public ResponseEntity<Map<String, Object>> getCurrentOnlineUsers() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> onlineStats = monitoringService.getCurrentOnlineUsers();
            
            response.put("success", true);
            response.put("message", "获取成功");
            response.put("data", onlineStats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取今日收入统计
     * @return 今日收入统计
     */
    @GetMapping("/revenue/today")
    public ResponseEntity<Map<String, Object>> getTodayRevenue() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> revenueStats = monitoringService.getTodayRevenue();
            
            response.put("success", true);
            response.put("message", "获取成功");
            response.put("data", revenueStats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取本周收入统计
     * @return 本周收入统计
     */
    @GetMapping("/revenue/weekly")
    public ResponseEntity<Map<String, Object>> getWeeklyRevenue() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> weeklyStats = monitoringService.getWeeklyRevenue();
            
            response.put("success", true);
            response.put("message", "获取成功");
            response.put("data", weeklyStats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取客流统计
     * @param days 统计天数，默认7天
     * @return 客流统计
     */
    @GetMapping("/customer-flow")
    public ResponseEntity<Map<String, Object>> getCustomerFlowStats(
            @RequestParam(defaultValue = "7") int days) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> flowStats = monitoringService.getCustomerFlowStats(days);
            
            response.put("success", true);
            response.put("message", "获取成功");
            response.put("data", flowStats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取热门座位统计
     * @param days 统计天数，默认7天
     * @return 热门座位统计
     */
    @GetMapping("/seats/popular")
    public ResponseEntity<Map<String, Object>> getPopularSeatsStats(
            @RequestParam(defaultValue = "7") int days) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> popularStats = monitoringService.getPopularSeatsStats(days);
            
            response.put("success", true);
            response.put("message", "获取成功");
            response.put("data", popularStats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取系统健康状态
     * @return 系统健康状态
     */
    @GetMapping("/system/health")
    public ResponseEntity<Map<String, Object>> getSystemHealth() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> health = monitoringService.getSystemHealth();
            
            response.put("success", true);
            response.put("message", "获取成功");
            response.put("data", health);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取综合仪表板数据
     * @return 综合仪表板数据
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> dashboard = new HashMap<>();
            
            // 获取各项统计数据
            dashboard.put("seatOverview", monitoringService.getRealTimeSeatOverview());
            dashboard.put("onlineUsers", monitoringService.getCurrentOnlineUsers());
            dashboard.put("todayRevenue", monitoringService.getTodayRevenue());
            dashboard.put("weeklyRevenue", monitoringService.getWeeklyRevenue());
            dashboard.put("monthlyRevenue", monitoringService.getMonthlyRevenue());
            dashboard.put("customerFlow", monitoringService.getCustomerFlowStats(7));
            dashboard.put("popularSeats", monitoringService.getPopularSeatsStats(7));
            dashboard.put("systemHealth", monitoringService.getSystemHealth());
            dashboard.put("recentActivities", monitoringService.getRecentActivities(10));
            
            response.put("success", true);
            response.put("message", "获取成功");
            response.put("data", dashboard);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
