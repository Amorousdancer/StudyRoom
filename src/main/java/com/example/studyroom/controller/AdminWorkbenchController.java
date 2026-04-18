package com.example.studyroom.controller;

import com.example.studyroom.entity.Admin;
import com.example.studyroom.service.AdminService;
import com.example.studyroom.service.AutoReleaseService;
import com.example.studyroom.service.OperationLogService;
import com.example.studyroom.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员工作台控制器
 */
@RestController
@RequestMapping("/api/admin/workbench")
public class AdminWorkbenchController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private AutoReleaseService autoReleaseService;

    @Autowired
    private OrderService orderService;

    /**
     * 获取管理员工作台数据
     * @param adminId 管理员ID
     * @return 工作台数据
     */
    @GetMapping("/{adminId}")
    public ResponseEntity<Map<String, Object>> getWorkbenchData(@PathVariable Long adminId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> workbenchData = new HashMap<>();

            // 管理员基本信息
            Admin admin = adminService.getAdminById(adminId);
            workbenchData.put("adminInfo", admin);

            // 今日操作统计
            int todayOperations = operationLogService.getAdminTodayOperationCount(adminId);
            workbenchData.put("todayOperations", todayOperations);

            // 最近操作记录
            List<com.example.studyroom.entity.OperationLog> recentLogs =
                operationLogService.getAdminLogs(adminId, 10);
            workbenchData.put("recentLogs", recentLogs);

            // 系统统计信息
            Map<String, Object> systemStats = adminService.getStatistics();
            workbenchData.put("systemStats", systemStats);

            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", workbenchData);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取待处理事项
     * @return 待处理事项列表
     */
    @GetMapping("/pending-tasks")
    public ResponseEntity<Map<String, Object>> getPendingTasks() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Map<String, Object>> pendingTasks = new java.util.ArrayList<>();

            // 即将过期的订单
            List<com.example.studyroom.entity.Order> expiringOrders = autoReleaseService.getOrdersExpiringSoon();
            if (!expiringOrders.isEmpty()) {
                pendingTasks.add(Map.of(
                    "type", "expiring_orders",
                    "title", "即将过期的订单",
                    "count", expiringOrders.size(),
                    "description", expiringOrders.size() + " 个订单即将过期"
                ));
            }

            // 已过期的订单
            List<com.example.studyroom.entity.Order> expiredOrders = orderService.getExpiredOrders();
            if (!expiredOrders.isEmpty()) {
                pendingTasks.add(Map.of(
                    "type", "expired_orders",
                    "title", "已过期的订单",
                    "count", expiredOrders.size(),
                    "description", expiredOrders.size() + " 个订单已过期待处理"
                ));
            }

            response.put("success", true);
            response.put("data", pendingTasks);
            response.put("total", pendingTasks.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取快捷操作
     * @return 快捷操作列表
     */
    @GetMapping("/quick-actions")
    public ResponseEntity<Map<String, Object>> getQuickActions() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Map<String, Object>> quickActions = new java.util.ArrayList<>();

            // 添加常用快捷操作
            quickActions.add(Map.of(
                "name", "添加管理员",
                "icon", "Plus",
                "route", "/admin/admins",
                "action", "add",
                "description", "快速添加新管理员"
            ));

            quickActions.add(Map.of(
                "name", "查看操作日志",
                "icon", "Document",
                "route", "/admin/operation-logs",
                "action", "view",
                "description", "查看系统操作记录"
            ));

            quickActions.add(Map.of(
                "name", "系统统计",
                "icon", "DataAnalysis",
                "route", "/admin/admins",
                "action", "statistics",
                "description", "查看系统统计信息"
            ));

            response.put("success", true);
            response.put("data", quickActions);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
