package com.example.studyroom.service;

import com.example.studyroom.entity.Order;
import com.example.studyroom.entity.Seat;
import com.example.studyroom.mapper.OrderMapper;
import com.example.studyroom.mapper.SeatMapper;
import com.example.studyroom.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 自动释放服务类
 * 处理过期订单的自动释放
 */
@Service
public class AutoReleaseService {

    private static final Logger logger = LoggerFactory.getLogger(AutoReleaseService.class);

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SeatReservationService seatReservationService;

    @Autowired
    private PlatformTransactionManager transactionManager;

    /**
     * 定时任务：每分钟检查一次过期订单
     */
    @Scheduled(fixedRate = 60000) // 每60秒执行一次
    public void processExpiredOrders() {
        try {
            logger.info("开始处理过期订单...");

            LocalDateTime currentTime = LocalDateTime.now();
            List<Order> expiredOrders = orderMapper.selectExpiredOrders(currentTime);

            if (expiredOrders.isEmpty()) {
                logger.info("没有发现过期订单");
                return;
            }

            logger.info("发现 {} 个过期订单", expiredOrders.size());

            int processedCount = 0;
            for (Order order : expiredOrders) {
                try {
                    // 使用 TransactionTemplate 编程式事务，避免 Spring 自调用事务失效问题
                    TransactionTemplate txTemplate = new TransactionTemplate(transactionManager);
                    Boolean result = txTemplate.execute(status -> {
                        try {
                            return doProcessExpiredOrder(order);
                        } catch (Exception e) {
                            status.setRollbackOnly();
                            logger.error("处理过期订单异常，已回滚，订单ID: {}, 错误: {}", order.getId(), e.getMessage());
                            return false;
                        }
                    });
                    if (Boolean.TRUE.equals(result)) {
                        processedCount++;
                    }
                } catch (Exception e) {
                    logger.error("处理过期订单失败，订单ID: {}, 错误: {}", order.getId(), e.getMessage());
                }
            }

            logger.info("过期订单处理完成，成功处理 {} 个订单", processedCount);

        } catch (Exception e) {
            logger.error("处理过期订单时发生异常: {}", e.getMessage(), e);
        }
    }

    /**
     * 处理单个过期订单（内部方法，事务由 TransactionTemplate 管理）
     * @param order 过期订单
     * @return 是否处理成功
     */
    private boolean doProcessExpiredOrder(Order order) {
        logger.info("处理过期订单: ID={}, 订单号={}, 用户ID={}, 座位ID={}, 版本={}",
                   order.getId(), order.getOrderNumber(), order.getUserId(), order.getSeatId(), order.getVersion());

        // 如果是使用中（状态=2）的订单过期，计算退款（使用统一的阶梯退款规则）
        if (order.getStatus() == 2) {
            BigDecimal refundAmount = seatReservationService.calculateRefundAmount(order);
            if (refundAmount.compareTo(BigDecimal.ZERO) > 0) {
                int addResult = userMapper.addBalanceAtomic(order.getUserId(), refundAmount);
                if (addResult > 0) {
                    orderMapper.updateRefundAmount(order.getId(), refundAmount);
                    logger.info("过期订单退款成功，订单ID: {}, 退款金额: {}", order.getId(), refundAmount);
                } else {
                    // 退款失败，中止处理，订单保持原状态，下个调度周期重试
                    logger.error("过期订单退款失败，跳过此订单，订单ID: {}", order.getId());
                    return false;
                }
            }
        }

        int updateResult = orderMapper.updateStatusWithOptimisticLock(
            order.getId(),
            order.getStatus(),
            3,
            order.getVersion()
        );

        if (updateResult <= 0) {
            logger.warn("订单状态已改变或版本不匹配，跳过处理，订单ID: {}", order.getId());
            return false;
        }

        Seat seat = seatMapper.selectByIdForUpdate(order.getSeatId());
        if (seat != null) {
            seat.setStatus(0);
            seat.setUpdateTime(LocalDateTime.now());
            int seatUpdateResult = seatMapper.update(seat);

            if (seatUpdateResult > 0) {
                logger.info("成功释放座位: ID={}, 座位号={}", seat.getId(), seat.getSeatNumber());
            } else {
                logger.error("释放座位失败，座位ID: {}", seat.getId());
            }
        }

        Order updatedOrder = orderMapper.selectById(order.getId());
        notificationService.sendSeatExpiredNotification(updatedOrder);

        logger.info("过期订单处理成功: 订单ID={}, 座位ID={}", order.getId(), order.getSeatId());
        return true;
    }

    /**
     * 手动处理过期订单（用于测试或手动触发）
     * @return 处理结果
     */
    public AutoReleaseResult processExpiredOrdersManually() {
        try {
            logger.info("手动处理过期订单...");

            LocalDateTime currentTime = LocalDateTime.now();
            List<Order> expiredOrders = orderMapper.selectExpiredOrders(currentTime);

            if (expiredOrders.isEmpty()) {
                return AutoReleaseResult.success("没有发现过期订单", 0);
            }

            int processedCount = 0;
            int failedCount = 0;

            for (Order order : expiredOrders) {
                try {
                    TransactionTemplate txTemplate = new TransactionTemplate(transactionManager);
                    Boolean result = txTemplate.execute(status -> {
                        try {
                            return doProcessExpiredOrder(order);
                        } catch (Exception e) {
                            status.setRollbackOnly();
                            return false;
                        }
                    });
                    if (Boolean.TRUE.equals(result)) {
                        processedCount++;
                    } else {
                        failedCount++;
                    }
                } catch (Exception e) {
                    logger.error("处理过期订单失败，订单ID: {}, 错误: {}", order.getId(), e.getMessage());
                    failedCount++;
                }
            }

            String message = String.format("处理完成，成功: %d, 失败: %d", processedCount, failedCount);
            return AutoReleaseResult.success(message, processedCount);

        } catch (Exception e) {
            logger.error("手动处理过期订单时发生异常: {}", e.getMessage(), e);
            return AutoReleaseResult.failure("处理失败: " + e.getMessage());
        }
    }

    /**
     * 检查指定订单是否过期
     * @param orderId 订单ID
     * @return 是否过期
     */
    public boolean isOrderExpired(Long orderId) {
        try {
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                return false;
            }

            LocalDateTime now = LocalDateTime.now();

            // 状态=1（已支付/预约中）：检查预约过期时间
            if (order.getStatus() == 1) {
                if (order.getReservationExpireTime() != null) {
                    return now.isAfter(order.getReservationExpireTime());
                }
                // 兼容旧数据：没有reservationExpireTime时用endTime
                if (order.getEndTime() != null) {
                    return now.isAfter(order.getEndTime());
                }
                return false;
            }

            // 状态=2（使用中）：检查套餐结束时间
            if (order.getStatus() == 2) {
                if (order.getEndTime() != null) {
                    return now.isAfter(order.getEndTime());
                }
                return false;
            }

            return false;
        } catch (Exception e) {
            logger.error("检查订单是否过期时发生异常，订单ID: {}, 错误: {}", orderId, e.getMessage());
            return false;
        }
    }

    /**
     * 获取即将过期的订单（提前5分钟提醒）
     * @return 即将过期的订单列表
     */
    public List<Order> getOrdersExpiringSoon() {
        try {
            LocalDateTime warningTime = LocalDateTime.now().plusMinutes(5);
            return orderMapper.selectOrdersExpiringSoon(warningTime);
        } catch (Exception e) {
            logger.error("获取即将过期订单时发生异常: {}", e.getMessage());
            return java.util.Collections.emptyList();
        }
    }

    /**
     * 自动释放结果类
     */
    public static class AutoReleaseResult {
        private boolean success;
        private String message;
        private int processedCount;

        private AutoReleaseResult(boolean success, String message, int processedCount) {
            this.success = success;
            this.message = message;
            this.processedCount = processedCount;
        }

        public static AutoReleaseResult success(String message, int processedCount) {
            return new AutoReleaseResult(true, message, processedCount);
        }

        public static AutoReleaseResult failure(String message) {
            return new AutoReleaseResult(false, message, 0);
        }

        // Getters
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public int getProcessedCount() { return processedCount; }
    }
}
