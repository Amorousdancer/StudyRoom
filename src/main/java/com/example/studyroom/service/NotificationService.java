package com.example.studyroom.service;

import com.example.studyroom.entity.Notification;
import com.example.studyroom.entity.Order;
import com.example.studyroom.entity.User;
import com.example.studyroom.mapper.NotificationMapper;
import com.example.studyroom.mapper.OrderMapper;
import com.example.studyroom.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知服务类
 */
@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private NotificationMapper notificationMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private UserMapper userMapper;

    /**
     * 创建通知
     * @param userId 用户ID
     * @param title 通知标题
     * @param content 通知内容
     * @param type 通知类型
     * @return 通知对象
     */
    @Transactional
    public Notification createNotification(Long userId, String title, String content, Integer type) {
        try {
            Notification notification = new Notification();
            notification.setUserId(userId);
            notification.setTitle(title);
            notification.setContent(content);
            notification.setType(type);
            notification.setIsRead(0); // 0-未读
            notification.setCreateTime(LocalDateTime.now());
            
            int result = notificationMapper.insert(notification);
            if (result > 0) {
                logger.info("通知创建成功: 用户ID={}, 标题={}", userId, title);
                return notification;
            } else {
                logger.error("通知创建失败: 用户ID={}, 标题={}", userId, title);
                return null;
            }
        } catch (Exception e) {
            logger.error("创建通知异常: 用户ID={}, 错误={}", userId, e.getMessage());
            return null;
        }
    }

    /**
     * 发送座位即将过期提醒
     * @param order 订单对象
     * @param minutesLeft 剩余分钟数
     */
    public void sendSeatExpiringSoonNotification(Order order, int minutesLeft) {
        String title = "座位即将过期提醒";
        String content = String.format("您预约的座位将在%d分钟后过期，请及时续费或结束使用。订单号：%s", 
                                      minutesLeft, order.getOrderNumber());
        
        createNotification(order.getUserId(), title, content, 1); // 1-提醒类型
        logger.info("发送座位即将过期提醒: 用户ID={}, 订单ID={}, 剩余{}分钟", 
                   order.getUserId(), order.getId(), minutesLeft);
    }

    /**
     * 发送座位已过期通知
     * @param order 订单对象
     */
    public void sendSeatExpiredNotification(Order order) {
        String title = "座位已过期";
        String content = String.format("您预约的座位已过期，系统已自动释放。订单号：%s，实际使用时长：%d分钟", 
                                      order.getOrderNumber(), 
                                      order.getActualDurationMinutes() != null ? order.getActualDurationMinutes() : 0);
        
        createNotification(order.getUserId(), title, content, 2); // 2-过期通知类型
        logger.info("发送座位已过期通知: 用户ID={}, 订单ID={}", order.getUserId(), order.getId());
    }

    /**
     * 发送座位预约成功通知
     * @param order 订单对象
     */
    public void sendSeatReservedNotification(Order order) {
        String title = "座位预约成功";
        String content = String.format("您已成功预约座位，订单号：%s。请及时开始使用。", order.getOrderNumber());
        
        createNotification(order.getUserId(), title, content, 3); // 3-预约成功类型
        logger.info("发送座位预约成功通知: 用户ID={}, 订单ID={}", order.getUserId(), order.getId());
    }

    /**
     * 发送座位使用开始通知
     * @param order 订单对象
     */
    public void sendSeatUsageStartedNotification(Order order) {
        String title = "座位使用开始";
        String content = String.format("您已开始使用座位，订单号：%s。预计结束时间：%s", 
                                      order.getOrderNumber(), 
                                      order.getEndTime() != null ? order.getEndTime().toString() : "未设置");
        
        createNotification(order.getUserId(), title, content, 4); // 4-使用开始类型
        logger.info("发送座位使用开始通知: 用户ID={}, 订单ID={}", order.getUserId(), order.getId());
    }

    /**
     * 发送座位使用结束通知
     * @param order 订单对象
     */
    public void sendSeatUsageEndedNotification(Order order) {
        String title = "座位使用结束";
        String content = String.format("您已结束使用座位，订单号：%s。实际使用时长：%d分钟", 
                                      order.getOrderNumber(), 
                                      order.getActualDurationMinutes() != null ? order.getActualDurationMinutes() : 0);
        
        createNotification(order.getUserId(), title, content, 5); // 5-使用结束类型
        logger.info("发送座位使用结束通知: 用户ID={}, 订单ID={}", order.getUserId(), order.getId());
    }

    /**
     * 发送余额不足提醒
     * @param userId 用户ID
     * @param currentBalance 当前余额
     * @param requiredAmount 需要金额
     */
    public void sendInsufficientBalanceNotification(Long userId, double currentBalance, double requiredAmount) {
        String title = "余额不足提醒";
        String content = String.format("您的账户余额不足，当前余额：%.2f元，需要：%.2f元。请及时充值。", 
                                      currentBalance, requiredAmount);
        
        createNotification(userId, title, content, 6); // 6-余额不足类型
        logger.info("发送余额不足提醒: 用户ID={}, 当前余额={}, 需要金额={}", userId, currentBalance, requiredAmount);
    }

    /**
     * 定时任务：检查即将过期的订单并发送提醒
     */
    @Scheduled(fixedRate = 300000) // 每5分钟执行一次
    public void checkExpiringOrdersAndNotify() {
        try {
            logger.info("开始检查即将过期的订单...");
            
            LocalDateTime currentTime = LocalDateTime.now();
            LocalDateTime warningTime = currentTime.plusMinutes(5); // 提前5分钟提醒
            
            // 查询即将过期的订单（5分钟内过期）
            List<Order> expiringOrders = orderMapper.selectOrdersExpiringSoon(warningTime);
            
            if (expiringOrders.isEmpty()) {
                logger.info("没有即将过期的订单");
                return;
            }
            
            logger.info("发现 {} 个即将过期的订单", expiringOrders.size());
            
            for (Order order : expiringOrders) {
                try {
                    if (order.getEndTime() != null) {
                        int minutesLeft = (int) java.time.Duration.between(currentTime, order.getEndTime()).toMinutes();
                        if (minutesLeft > 0 && minutesLeft <= 5) {
                            sendSeatExpiringSoonNotification(order, minutesLeft);
                        }
                    }
                } catch (Exception e) {
                    logger.error("发送即将过期提醒失败，订单ID: {}, 错误: {}", order.getId(), e.getMessage());
                }
            }
            
        } catch (Exception e) {
            logger.error("检查即将过期订单时发生异常: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取用户未读通知数量
     * @param userId 用户ID
     * @return 未读通知数量
     */
    public int getUnreadNotificationCount(Long userId) {
        try {
            return notificationMapper.countUnreadByUserId(userId);
        } catch (Exception e) {
            logger.error("获取未读通知数量失败，用户ID: {}, 错误: {}", userId, e.getMessage());
            return 0;
        }
    }

    /**
     * 获取用户通知列表
     * @param userId 用户ID
     * @return 通知列表
     */
    public List<Notification> getUserNotifications(Long userId) {
        try {
            return notificationMapper.selectByUserId(userId);
        } catch (Exception e) {
            logger.error("获取用户通知列表失败，用户ID: {}, 错误: {}", userId, e.getMessage());
            return java.util.Collections.emptyList();
        }
    }

    /**
     * 删除有编码问题的通知
     * @param userId 用户ID
     * @return 删除数量
     */
    @Transactional
    public int deleteBadEncodingNotifications(Long userId) {
        try {
            List<Notification> notifications = notificationMapper.selectByUserId(userId);
            int deletedCount = 0;
            
            for (Notification notification : notifications) {
                // 检查标题或内容是否包含问号或其他乱码字符（编码问题）
                String title = notification.getTitle();
                String content = notification.getContent();
                
                // 检查是否包含问号、乱码字符或非正常中文字符
                boolean hasBadEncoding = title.contains("?") || content.contains("?") ||
                                       title.matches(".*[åæçèéêëìíîïðñòóôõöøùúûüýþÿ].*") ||
                                       content.matches(".*[åæçèéêëìíîïðñòóôõöøùúûüýþÿ].*") ||
                                       title.matches(".*[æ¨çå°å¨åéå°æï¼è¯·åæ¶ç»­è´¹æç»æä½¿ç¨ã].*") ||
                                       content.matches(".*[æ¨çå°å¨åéå°æï¼è¯·åæ¶ç»­è´¹æç»æä½¿ç¨ã].*");
                
                if (hasBadEncoding) {
                    int result = notificationMapper.deleteById(notification.getId());
                    if (result > 0) {
                        deletedCount++;
                        logger.info("删除有编码问题的通知: ID={}, 标题={}", notification.getId(), notification.getTitle());
                    }
                }
            }
            
            logger.info("删除有编码问题的通知完成: 用户ID={}, 删除数量={}", userId, deletedCount);
            return deletedCount;
        } catch (Exception e) {
            logger.error("删除有编码问题的通知失败，用户ID: {}, 错误: {}", userId, e.getMessage());
            return 0;
        }
    }

    /**
     * 删除单个通知
     * @param notificationId 通知ID
     * @param userId 用户ID
     * @return 是否成功
     */
    @Transactional
    public boolean deleteNotification(Long notificationId, Long userId) {
        try {
            Notification notification = notificationMapper.selectById(notificationId);
            if (notification == null || !notification.getUserId().equals(userId)) {
                logger.warn("通知不存在或不属于该用户: 通知ID={}, 用户ID={}", notificationId, userId);
                return false;
            }
            
            int result = notificationMapper.deleteById(notificationId);
            if (result > 0) {
                logger.info("删除通知成功: 通知ID={}, 用户ID={}, 标题={}", notificationId, userId, notification.getTitle());
                return true;
            } else {
                logger.error("删除通知失败: 通知ID={}, 用户ID={}", notificationId, userId);
                return false;
            }
        } catch (Exception e) {
            logger.error("删除通知异常: 通知ID={}, 用户ID={}, 错误={}", notificationId, userId, e.getMessage());
            return false;
        }
    }

    /**
     * 删除用户所有通知
     * @param userId 用户ID
     * @return 删除数量
     */
    @Transactional
    public int deleteAllUserNotifications(Long userId) {
        try {
            List<Notification> notifications = notificationMapper.selectByUserId(userId);
            int deletedCount = 0;
            
            for (Notification notification : notifications) {
                int result = notificationMapper.deleteById(notification.getId());
                if (result > 0) {
                    deletedCount++;
                    logger.info("删除通知: ID={}, 标题={}", notification.getId(), notification.getTitle());
                }
            }
            
            logger.info("删除用户所有通知完成: 用户ID={}, 删除数量={}", userId, deletedCount);
            return deletedCount;
        } catch (Exception e) {
            logger.error("删除用户所有通知失败，用户ID: {}, 错误: {}", userId, e.getMessage());
            return 0;
        }
    }

    /**
     * 标记通知为已读
     * @param notificationId 通知ID
     * @param userId 用户ID
     * @return 是否成功
     */
    @Transactional
    public boolean markNotificationAsRead(Long notificationId, Long userId) {
        try {
            Notification notification = notificationMapper.selectById(notificationId);
            if (notification == null || !notification.getUserId().equals(userId)) {
                return false;
            }
            
            notification.setIsRead(1); // 1-已读
            int result = notificationMapper.update(notification);
            
            if (result > 0) {
                logger.info("通知标记为已读: 通知ID={}, 用户ID={}", notificationId, userId);
                return true;
            } else {
                logger.error("标记通知为已读失败: 通知ID={}, 用户ID={}", notificationId, userId);
                return false;
            }
        } catch (Exception e) {
            logger.error("标记通知为已读异常: 通知ID={}, 用户ID={}, 错误={}", notificationId, userId, e.getMessage());
            return false;
        }
    }

    /**
     * 标记用户所有通知为已读
     * @param userId 用户ID
     * @return 是否成功
     */
    @Transactional
    public boolean markAllNotificationsAsRead(Long userId) {
        try {
            int result = notificationMapper.markAllAsReadByUserId(userId);
            logger.info("标记用户所有通知为已读: 用户ID={}, 影响行数={}", userId, result);
            return result > 0;
        } catch (Exception e) {
            logger.error("标记用户所有通知为已读异常: 用户ID={}, 错误={}", userId, e.getMessage());
            return false;
        }
    }

    /**
     * 删除过期通知（30天前）
     */
    @Scheduled(cron = "0 0 2 * * ?") // 每天凌晨2点执行
    public void deleteExpiredNotifications() {
        try {
            logger.info("开始删除过期通知...");
            
            LocalDateTime expiredTime = LocalDateTime.now().minusDays(30);
            int deletedCount = notificationMapper.deleteExpiredNotifications(expiredTime);
            
            logger.info("删除过期通知完成，删除数量: {}", deletedCount);
        } catch (Exception e) {
            logger.error("删除过期通知时发生异常: {}", e.getMessage(), e);
        }
    }

    /**
     * 广播通知给所有用户
     * @param title 通知标题
     * @param content 通知内容
     * @param type 通知类型
     * @return 发送成功的用户数量
     */
    @Transactional
    public int broadcastNotificationToAllUsers(String title, String content, Integer type) {
        try {
            logger.info("开始广播通知给所有用户: 标题={}", title);
            
            // 获取所有正常状态的用户
            List<User> allUsers = userMapper.selectByStatus(1); // 1-正常状态
            
            if (allUsers.isEmpty()) {
                logger.info("没有找到正常状态的用户");
                return 0;
            }
            
            int successCount = 0;
            int failCount = 0;
            
            for (User user : allUsers) {
                try {
                    Notification notification = createNotification(user.getId(), title, content, type);
                    if (notification != null) {
                        successCount++;
                    } else {
                        failCount++;
                        logger.warn("为用户 {} 创建通知失败", user.getUsername());
                    }
                } catch (Exception e) {
                    failCount++;
                    logger.error("为用户 {} 创建通知异常: {}", user.getUsername(), e.getMessage());
                }
            }
            
            logger.info("广播通知完成: 总用户数={}, 成功={}, 失败={}", 
                       allUsers.size(), successCount, failCount);
            
            return successCount;
        } catch (Exception e) {
            logger.error("广播通知给所有用户时发生异常: {}", e.getMessage(), e);
            return 0;
        }
    }

    /**
     * 广播通知给指定用户列表
     * @param userIds 用户ID列表
     * @param title 通知标题
     * @param content 通知内容
     * @param type 通知类型
     * @return 发送成功的用户数量
     */
    @Transactional
    public int broadcastNotificationToUsers(List<Long> userIds, String title, String content, Integer type) {
        try {
            logger.info("开始广播通知给指定用户: 标题={}, 用户数量={}", title, userIds.size());
            
            if (userIds.isEmpty()) {
                logger.info("用户ID列表为空");
                return 0;
            }
            
            int successCount = 0;
            int failCount = 0;
            
            for (Long userId : userIds) {
                try {
                    // 验证用户是否存在且状态正常
                    User user = userMapper.selectById(userId);
                    if (user == null || user.getStatus() != 1) {
                        failCount++;
                        logger.warn("用户ID {} 不存在或状态异常", userId);
                        continue;
                    }
                    
                    Notification notification = createNotification(userId, title, content, type);
                    if (notification != null) {
                        successCount++;
                    } else {
                        failCount++;
                        logger.warn("为用户ID {} 创建通知失败", userId);
                    }
                } catch (Exception e) {
                    failCount++;
                    logger.error("为用户ID {} 创建通知异常: {}", userId, e.getMessage());
                }
            }
            
            logger.info("广播通知给指定用户完成: 总用户数={}, 成功={}, 失败={}", 
                       userIds.size(), successCount, failCount);
            
            return successCount;
        } catch (Exception e) {
            logger.error("广播通知给指定用户时发生异常: {}", e.getMessage(), e);
            return 0;
        }
    }

    /**
     * 清理所有有问题的通知（包含问号的通知）
     * @return 删除数量
     */
    @Transactional
    public int cleanupQuestionMarkNotifications() {
        try {
            List<Notification> allNotifications = notificationMapper.selectAll();
            int deletedCount = 0;
            
            for (Notification notification : allNotifications) {
                String title = notification.getTitle();
                String content = notification.getContent();
                
                // 检查是否包含问号
                boolean hasQuestionMark = (title != null && title.contains("?")) || 
                                        (content != null && content.contains("?"));
                
                if (hasQuestionMark) {
                    int result = notificationMapper.deleteById(notification.getId());
                    if (result > 0) {
                        deletedCount++;
                        logger.info("删除包含问号的通知: ID={}, 标题={}", notification.getId(), notification.getTitle());
                    }
                }
            }
            
            logger.info("清理包含问号的通知完成，删除数量: {}", deletedCount);
            return deletedCount;
        } catch (Exception e) {
            logger.error("清理包含问号的通知失败，错误: {}", e.getMessage());
            return 0;
        }
    }
}
