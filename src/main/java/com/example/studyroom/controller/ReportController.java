package com.example.studyroom.controller;

import com.example.studyroom.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/revenue")
    public ResponseEntity<Map<String, Object>> getRevenueReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "day") String groupBy) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> report = reportService.getRevenueReport(startDate, endDate, groupBy);
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", report);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/customer-flow")
    public ResponseEntity<Map<String, Object>> getCustomerFlowReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> report = reportService.getCustomerFlowReport(startDate, endDate);
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", report);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/seat-utilization")
    public ResponseEntity<Map<String, Object>> getSeatUtilizationReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> report = reportService.getSeatUtilizationReport(startDate, endDate);
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", report);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/user-activity")
    public ResponseEntity<Map<String, Object>> getUserActivityReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> report = reportService.getUserActivityReport(startDate, endDate);
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", report);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getOverviewReport() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> report = reportService.getOverviewReport();
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", report);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
