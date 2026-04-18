package com.example.studyroom.controller;

import com.example.studyroom.entity.Admin;
import com.example.studyroom.security.JwtUtils;
import com.example.studyroom.security.UserPrincipal;
import com.example.studyroom.service.AdminService;
import com.example.studyroom.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody Map<String, String> loginRequest,
            HttpServletRequest httpRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            String username = loginRequest.get("username");
            String password = loginRequest.get("password");

            if (username == null || username.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "用户名不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            if (password == null || password.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "密码不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            Admin admin = adminService.login(username, password, httpRequest);

            String token = jwtUtils.generateToken(admin.getId(), admin.getUsername(), "ADMIN");

            response.put("success", true);
            response.put("message", "登录成功");
            response.put("data", admin);
            response.put("token", token);
            response.put("tokenType", "Bearer");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 注册新管理员（需要超级管理员权限）
     */
    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> register(
            @RequestBody Admin admin,
            @AuthenticationPrincipal UserPrincipal currentUser,
            HttpServletRequest httpRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 验证当前用户是超级管理员
            Admin currentAdmin = adminService.getAdminByIdInternal(currentUser.getId());
            if (currentAdmin == null || currentAdmin.getRole() != 2) {
                response.put("success", false);
                response.put("message", "只有超级管理员才能注册新管理员");
                return ResponseEntity.status(403).body(response);
            }

            boolean success = adminService.register(admin, currentUser.getId(), httpRequest);
            if (success) {
                response.put("success", true);
                response.put("message", "管理员注册成功");
                response.put("data", admin);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "管理员注册失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 根据ID查询管理员
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getAdminById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Admin admin = adminService.getAdminById(id);
            if (admin != null) {
                response.put("success", true);
                response.put("message", "查询成功");
                response.put("data", admin);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "管理员不存在");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取所有管理员
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllAdmins() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Admin> admins = adminService.getAllAdmins();
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", admins);
            response.put("total", admins.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 分页查询管理员
     */
    @GetMapping("/page")
    public ResponseEntity<Map<String, Object>> getAdminsPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Admin> admins = adminService.getAdminsPage(page, size);
            int total = adminService.getAdminCount();
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", admins);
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
     * 更新管理员信息
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateAdmin(@PathVariable Long id, @RequestBody Admin admin) {
        Map<String, Object> response = new HashMap<>();
        try {
            admin.setId(id);
            boolean success = adminService.updateAdmin(admin);
            if (success) {
                response.put("success", true);
                response.put("message", "更新成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "更新失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 修改密码（本人）
     */
    @PutMapping("/{id}/password")
    public ResponseEntity<Map<String, Object>> updatePassword(
            @PathVariable Long id,
            @RequestBody Map<String, String> passwordRequest,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 只能修改自己的密码
            if (!id.equals(currentUser.getId())) {
                response.put("success", false);
                response.put("message", "只能修改自己的密码");
                return ResponseEntity.status(403).body(response);
            }

            String oldPassword = passwordRequest.get("oldPassword");
            String newPassword = passwordRequest.get("newPassword");

            if (oldPassword == null || oldPassword.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "旧密码不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            if (newPassword == null || newPassword.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "新密码不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            boolean success = adminService.updatePassword(id, oldPassword, newPassword);
            if (success) {
                response.put("success", true);
                response.put("message", "密码更新成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "密码更新失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 更新管理员状态
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateStatus(
            @PathVariable Long id,
            @RequestParam Integer status,
            @AuthenticationPrincipal UserPrincipal currentUser,
            HttpServletRequest httpRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 验证当前用户是超级管理员
            Admin currentAdmin = adminService.getAdminByIdInternal(currentUser.getId());
            if (currentAdmin == null || currentAdmin.getRole() != 2) {
                response.put("success", false);
                response.put("message", "只有超级管理员才能修改状态");
                return ResponseEntity.status(403).body(response);
            }

            // 不能禁用自己
            if (id.equals(currentUser.getId())) {
                response.put("success", false);
                response.put("message", "不能修改自己的状态");
                return ResponseEntity.badRequest().body(response);
            }

            boolean success = adminService.updateStatus(id, status);
            if (success) {
                Admin targetAdmin = adminService.getAdminById(id);
                operationLogService.log(currentUser.getId(), "更新管理员状态",
                    (status == 1 ? "启用" : "禁用") + "管理员: " + targetAdmin.getUsername(), httpRequest);
                response.put("success", true);
                response.put("message", "状态更新成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "状态更新失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 删除管理员（需要超级管理员权限）
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteAdmin(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (currentUser == null || currentUser.getId() == null) {
                response.put("success", false);
                response.put("message", "未认证的管理员");
                return ResponseEntity.status(401).body(response);
            }

            boolean success = adminService.deleteAdmin(id, currentUser.getId());
            if (success) {
                response.put("success", true);
                response.put("message", "删除成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "删除失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取管理员统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> stats = adminService.getStatistics();
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", stats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 重置管理员密码（超级管理员功能）
     */
    @PostMapping("/{id}/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(
            @PathVariable Long id,
            @RequestBody Map<String, String> passwordRequest,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 验证当前用户是超级管理员
            Admin currentAdmin = adminService.getAdminByIdInternal(currentUser.getId());
            if (currentAdmin == null || currentAdmin.getRole() != 2) {
                response.put("success", false);
                response.put("message", "只有超级管理员才能重置密码");
                return ResponseEntity.status(403).body(response);
            }

            String newPassword = passwordRequest.get("newPassword");

            if (newPassword == null || newPassword.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "新密码不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            if (newPassword.length() < 6) {
                response.put("success", false);
                response.put("message", "新密码长度不能少于6位");
                return ResponseEntity.badRequest().body(response);
            }

            boolean success = adminService.resetPassword(id, newPassword);
            if (success) {
                response.put("success", true);
                response.put("message", "密码重置成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "密码重置失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
