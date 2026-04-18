package com.example.studyroom.controller;

import com.example.studyroom.entity.OperationLog;
import com.example.studyroom.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 操作日志控制器
 */
@RestController
@RequestMapping("/api/operation-logs")
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 分页获取所有操作日志
     * @param page 页码
     * @param size 每页大小
     * @return 操作日志列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<OperationLog> logs = operationLogService.getAllLogs(page, size);
            int total = operationLogService.getTotalLogs();

            response.put("success", true);
            response.put("data", logs);
            response.put("total", total);
            response.put("page", page);
            response.put("size", size);
            response.put("totalPages", (total + size - 1) / size);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取管理员的操作日志
     * @param adminId 管理员ID
     * @param limit 限制数量
     * @return 操作日志列表
     */
    @GetMapping("/admin/{adminId}")
    public ResponseEntity<Map<String, Object>> getAdminLogs(
            @PathVariable Long adminId,
            @RequestParam(defaultValue = "50") int limit) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<OperationLog> logs = operationLogService.getAdminLogs(adminId, limit);

            response.put("success", true);
            response.put("data", logs);
            response.put("total", logs.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 根据时间范围获取操作日志
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 操作日志列表
     */
    @GetMapping("/time-range")
    public ResponseEntity<Map<String, Object>> getLogsByTimeRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<OperationLog> logs = operationLogService.getLogsByTimeRange(startTime, endTime);

            response.put("success", true);
            response.put("data", logs);
            response.put("total", logs.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 根据操作类型获取日志
     * @param operation 操作类型
     * @return 操作日志列表
     */
    @GetMapping("/operation/{operation}")
    public ResponseEntity<Map<String, Object>> getLogsByOperation(@PathVariable String operation) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<OperationLog> logs = operationLogService.getLogsByOperation(operation);

            response.put("success", true);
            response.put("data", logs);
            response.put("total", logs.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取操作日志统计信息
     * @return 统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("todayOperations", operationLogService.getTodayOperationCount());
            stats.put("activeAdminsLast7Days", operationLogService.getActiveAdminsLast7Days());
            stats.put("totalLogs", operationLogService.getTotalLogs());

            response.put("success", true);
            response.put("data", stats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}