package com.example.studyroom.controller;

import com.example.studyroom.entity.Admin;
import com.example.studyroom.security.UserPrincipal;
import com.example.studyroom.service.AdminService;
import com.example.studyroom.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 批量操作控制器
 */
@RestController
@RequestMapping("/api/admin/batch")
public class BatchOperationController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 批量删除管理员
     */
    @DeleteMapping("/delete")
    public ResponseEntity<Map<String, Object>> batchDelete(
            @RequestBody List<Long> ids,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (ids == null || ids.isEmpty()) {
                response.put("success", false);
                response.put("message", "管理员ID列表不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            Long currentAdminId = currentUser.getId();

            // 验证当前用户是超级管理员
            Admin currentAdmin = adminService.getAdminByIdInternal(currentAdminId);
            if (currentAdmin == null || currentAdmin.getRole() != 2) {
                response.put("success", false);
                response.put("message", "只有超级管理员才能批量删除");
                return ResponseEntity.status(403).body(response);
            }

            int successCount = 0;
            int failCount = 0;
            List<String> errors = new java.util.ArrayList<>();

            for (Long id : ids) {
                try {
                    boolean result = adminService.deleteAdmin(id, currentAdminId);
                    if (result) {
                        successCount++;
                    } else {
                        failCount++;
                    }
                } catch (Exception e) {
                    failCount++;
                    errors.add("ID " + id + ": " + e.getMessage());
                }
            }

            response.put("success", true);
            response.put("message", String.format("批量删除完成：成功 %d 个，失败 %d 个", successCount, failCount));
            response.put("data", Map.of(
                "successCount", successCount,
                "failCount", failCount,
                "total", ids.size(),
                "errors", errors
            ));

            operationLogService.log(currentAdminId, "批量删除管理员",
                String.format("批量删除管理员：%d个成功，%d个失败", successCount, failCount));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 批量更新管理员状态
     */
    @PutMapping("/status")
    public ResponseEntity<Map<String, Object>> batchUpdateStatus(
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        Map<String, Object> response = new HashMap<>();
        try {
            @SuppressWarnings("unchecked")
            List<Long> ids = (List<Long>) request.get("ids");
            Integer status = (Integer) request.get("status");

            if (ids == null || ids.isEmpty()) {
                response.put("success", false);
                response.put("message", "管理员ID列表不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            if (status == null || (status != 0 && status != 1)) {
                response.put("success", false);
                response.put("message", "状态值无效");
                return ResponseEntity.badRequest().body(response);
            }

            int successCount = 0;
            int failCount = 0;

            for (Long id : ids) {
                try {
                    boolean result = adminService.updateStatus(id, status);
                    if (result) {
                        successCount++;
                    } else {
                        failCount++;
                    }
                } catch (Exception e) {
                    failCount++;
                }
            }

            String statusText = status == 1 ? "启用" : "禁用";
            response.put("success", true);
            response.put("message", String.format("批量%s完成：成功 %d 个，失败 %d 个", statusText, successCount, failCount));
            response.put("data", Map.of(
                "successCount", successCount,
                "failCount", failCount,
                "total", ids.size()
            ));

            operationLogService.log(currentUser.getId(), "批量更新管理员状态",
                String.format("批量%s管理员：%d个成功，%d个失败", statusText, successCount, failCount));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 批量更新管理员角色
     */
    @PutMapping("/role")
    public ResponseEntity<Map<String, Object>> batchUpdateRole(
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 验证当前用户是超级管理员
            Admin currentAdmin = adminService.getAdminByIdInternal(currentUser.getId());
            if (currentAdmin == null || currentAdmin.getRole() != 2) {
                response.put("success", false);
                response.put("message", "只有超级管理员才能批量修改角色");
                return ResponseEntity.status(403).body(response);
            }

            @SuppressWarnings("unchecked")
            List<Long> ids = (List<Long>) request.get("ids");
            Integer role = (Integer) request.get("role");

            if (ids == null || ids.isEmpty()) {
                response.put("success", false);
                response.put("message", "管理员ID列表不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            if (role == null || (role != 1 && role != 2)) {
                response.put("success", false);
                response.put("message", "角色值无效");
                return ResponseEntity.badRequest().body(response);
            }

            int successCount = 0;
            int failCount = 0;

            for (Long id : ids) {
                try {
                    Admin admin = new Admin();
                    admin.setId(id);
                    admin.setRole(role);
                    boolean result = adminService.updateAdmin(admin);
                    if (result) {
                        successCount++;
                    } else {
                        failCount++;
                    }
                } catch (Exception e) {
                    failCount++;
                }
            }

            String roleText = role == 2 ? "超级管理员" : "普通管理员";
            response.put("success", true);
            response.put("message", String.format("批量设置角色完成：%s，成功 %d 个，失败 %d 个", roleText, successCount, failCount));
            response.put("data", Map.of(
                "successCount", successCount,
                "failCount", failCount,
                "total", ids.size()
            ));

            operationLogService.log(currentUser.getId(), "批量更新管理员角色",
                String.format("批量设置%s：%d个成功，%d个失败", roleText, successCount, failCount));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
