package com.example.studyroom.controller;

import com.example.studyroom.security.UserPrincipal;
import com.example.studyroom.service.NotificationService;
import com.example.studyroom.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通知管理控制器
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 获取用户通知列表
     * @param userId 用户ID
     * @return 通知列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserNotifications(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<com.example.studyroom.entity.Notification> notifications = notificationService.getUserNotifications(userId);
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", notifications);
            response.put("total", notifications.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取用户未读通知数量
     * @param userId 用户ID
     * @return 未读数量
     */
    @GetMapping("/user/{userId}/unread-count")
    public ResponseEntity<Map<String, Object>> getUnreadCount(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            int count = notificationService.getUnreadNotificationCount(userId);
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", count);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 标记通知为已读
     * @param notificationId 通知ID
     * @param userId 用户ID
     * @return 操作结果
     */
    @PostMapping("/{notificationId}/mark-read")
    public ResponseEntity<Map<String, Object>> markAsRead(@PathVariable Long notificationId, @RequestParam Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = notificationService.markNotificationAsRead(notificationId, userId);
            if (success) {
                response.put("success", true);
                response.put("message", "标记成功");
            } else {
                response.put("success", false);
                response.put("message", "标记失败");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 标记所有通知为已读
     * @param userId 用户ID
     * @return 操作结果
     */
    @PostMapping("/user/{userId}/mark-all-read")
    public ResponseEntity<Map<String, Object>> markAllAsRead(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = notificationService.markAllNotificationsAsRead(userId);
            if (success) {
                response.put("success", true);
                response.put("message", "标记成功");
            } else {
                response.put("success", false);
                response.put("message", "标记失败");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 删除通知
     * @param notificationId 通知ID
     * @param userId 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<Map<String, Object>> deleteNotification(@PathVariable Long notificationId, @RequestParam Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = notificationService.deleteNotification(notificationId, userId);
            if (success) {
                response.put("success", true);
                response.put("message", "删除成功");
            } else {
                response.put("success", false);
                response.put("message", "删除失败");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 管理员广播通知给所有用户
     * @param request 广播通知请求
     * @return 操作结果
     */
    @PostMapping("/admin/broadcast-all")
    public ResponseEntity<Map<String, Object>> broadcastNotificationToAllUsers(
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal UserPrincipal currentUser,
            HttpServletRequest httpRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            String title = request.get("title").toString();
            String content = request.get("content").toString();
            Integer type = Integer.valueOf(request.get("type").toString());

            if (title == null || title.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "通知标题不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            if (content == null || content.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "通知内容不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            if (type == null || type < 1 || type > 11) {
                response.put("success", false);
                response.put("message", "通知类型无效");
                return ResponseEntity.badRequest().body(response);
            }

            int successCount = notificationService.broadcastNotificationToAllUsers(title, content, type);

            operationLogService.log(currentUser.getId(), "广播通知",
                "广播通知给所有用户: " + title + "，共 " + successCount + " 人", httpRequest);

            response.put("success", true);
            response.put("message", "广播通知发送成功，共发送给 " + successCount + " 个用户");
            response.put("successCount", successCount);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "广播通知发送失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 管理员广播通知给指定用户列表
     * @param request 广播通知请求
     * @return 操作结果
     */
    @PostMapping("/admin/broadcast-users")
    public ResponseEntity<Map<String, Object>> broadcastNotificationToUsers(
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal UserPrincipal currentUser,
            HttpServletRequest httpRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            String title = request.get("title").toString();
            String content = request.get("content").toString();
            Integer type = Integer.valueOf(request.get("type").toString());
            @SuppressWarnings("unchecked")
            List<Object> userIds = (List<Object>) request.get("userIds");
            
            if (title == null || title.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "通知标题不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (content == null || content.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "通知内容不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (type == null || type < 1 || type > 11) {
                response.put("success", false);
                response.put("message", "通知类型无效");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (userIds == null || userIds.isEmpty()) {
                response.put("success", false);
                response.put("message", "用户ID列表不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 转换用户ID列表
            List<Long> userIdList = new ArrayList<>();
            for (Object userId : userIds) {
                userIdList.add(Long.valueOf(userId.toString()));
            }
            
            int successCount = notificationService.broadcastNotificationToUsers(userIdList, title, content, type);

            operationLogService.log(currentUser.getId(), "定向广播通知",
                "发送通知给 " + userIdList.size() + " 个用户: " + title + "，成功 " + successCount + " 个", httpRequest);

            response.put("success", true);
            response.put("message", "广播通知发送成功，共发送给 " + successCount + " 个用户");
            response.put("successCount", successCount);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "广播通知发送失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 清理有问题的通知（包含问号的通知）
     * @return 操作结果
     */
    @DeleteMapping("/admin/cleanup")
    public ResponseEntity<Map<String, Object>> cleanupNotifications() {
        Map<String, Object> response = new HashMap<>();
        try {
            // 删除标题或内容包含问号的通知
            int deletedCount = notificationService.cleanupQuestionMarkNotifications();
            
            response.put("success", true);
            response.put("message", "清理完成，共删除 " + deletedCount + " 条有问题的通知");
            response.put("deletedCount", deletedCount);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "清理失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}