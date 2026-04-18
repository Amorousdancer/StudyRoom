package com.example.studyroom.controller;

import com.example.studyroom.entity.PackageInfo;
import com.example.studyroom.security.UserPrincipal;
import com.example.studyroom.service.OperationLogService;
import com.example.studyroom.service.PackageService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 套餐控制器
 */
@RestController
@RequestMapping("/api/packages")
public class PackageController {
    
    @Autowired
    private PackageService packageService;

    @Autowired
    private OperationLogService operationLogService;
    
    /**
     * 添加套餐
     * @param packageInfo 套餐对象
     * @return 响应结果
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> addPackage(
            @RequestBody PackageInfo packageInfo,
            @AuthenticationPrincipal UserPrincipal currentUser,
            HttpServletRequest httpRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = packageService.addPackage(packageInfo);
            if (success) {
                operationLogService.log(currentUser.getId(), "添加套餐",
                    "添加套餐: " + packageInfo.getName(), httpRequest);
                response.put("success", true);
                response.put("message", "套餐添加成功");
                response.put("data", packageInfo);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "套餐添加失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 删除套餐
     * @param id 套餐ID
     * @return 响应结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deletePackage(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser,
            HttpServletRequest httpRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = packageService.deletePackage(id);
            if (success) {
                operationLogService.log(currentUser.getId(), "删除套餐",
                    "删除套餐ID: " + id, httpRequest);
                response.put("success", true);
                response.put("message", "套餐删除成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "套餐删除失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 更新套餐
     * @param id 套餐ID
     * @param packageInfo 套餐对象
     * @return 响应结果
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updatePackage(
            @PathVariable Long id, @RequestBody PackageInfo packageInfo,
            @AuthenticationPrincipal UserPrincipal currentUser,
            HttpServletRequest httpRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            packageInfo.setId(id);
            boolean success = packageService.updatePackage(packageInfo);
            if (success) {
                operationLogService.log(currentUser.getId(), "更新套餐",
                    "更新套餐: " + packageInfo.getName(), httpRequest);
                response.put("success", true);
                response.put("message", "套餐更新成功");
                response.put("data", packageInfo);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "套餐更新失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 根据ID查询套餐
     * @param id 套餐ID
     * @return 响应结果
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getPackageById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            PackageInfo packageInfo = packageService.getPackageById(id);
            if (packageInfo != null) {
                response.put("success", true);
                response.put("message", "查询成功");
                response.put("data", packageInfo);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "套餐不存在");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 查询所有套餐
     * @return 响应结果
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllPackages() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<PackageInfo> packages = packageService.getAllPackages();
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", packages);
            response.put("total", packages.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 查询启用的套餐
     * @return 响应结果
     */
    @GetMapping("/enabled")
    public ResponseEntity<Map<String, Object>> getEnabledPackages() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<PackageInfo> packages = packageService.getEnabledPackages();
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", packages);
            response.put("total", packages.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 根据状态查询套餐
     * @param isEnabled 是否启用
     * @return 响应结果
     */
    @GetMapping("/status/{isEnabled}")
    public ResponseEntity<Map<String, Object>> getPackagesByStatus(@PathVariable Integer isEnabled) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<PackageInfo> packages = packageService.getPackagesByStatus(isEnabled);
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", packages);
            response.put("total", packages.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 分页查询套餐
     * @param page 页码
     * @param size 每页大小
     * @return 响应结果
     */
    @GetMapping("/page")
    public ResponseEntity<Map<String, Object>> getPackagesByPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<PackageInfo> packages = packageService.getPackagesByPage(page, size);
            int total = packageService.getPackageCount();
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", packages);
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
     * 更新套餐状态
     * @param id 套餐ID
     * @param isEnabled 是否启用
     * @return 响应结果
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updatePackageStatus(@PathVariable Long id, @RequestParam Integer isEnabled) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = packageService.updatePackageStatus(id, isEnabled);
            if (success) {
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
     * 启用套餐
     * @param id 套餐ID
     * @return 响应结果
     */
    @PutMapping("/{id}/enable")
    public ResponseEntity<Map<String, Object>> enablePackage(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = packageService.enablePackage(id);
            if (success) {
                response.put("success", true);
                response.put("message", "套餐启用成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "套餐启用失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 禁用套餐
     * @param id 套餐ID
     * @return 响应结果
     */
    @PutMapping("/{id}/disable")
    public ResponseEntity<Map<String, Object>> disablePackage(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = packageService.disablePackage(id);
            if (success) {
                response.put("success", true);
                response.put("message", "套餐禁用成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "套餐禁用失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 根据时长查询套餐
     * @param durationMinutes 时长（分钟）
     * @return 响应结果
     */
    @GetMapping("/duration/{durationMinutes}")
    public ResponseEntity<Map<String, Object>> getPackagesByDuration(@PathVariable Integer durationMinutes) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<PackageInfo> packages = packageService.getPackagesByDuration(durationMinutes);
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", packages);
            response.put("total", packages.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 批量更新套餐排序
     * @param packages 套餐列表
     * @return 响应结果
     */
    @PutMapping("/sort")
    public ResponseEntity<Map<String, Object>> updatePackageSort(@RequestBody List<PackageInfo> packages) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = packageService.updatePackageSort(packages);
            if (success) {
                response.put("success", true);
                response.put("message", "排序更新成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "排序更新失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
