package com.example.studyroom.service;

import com.example.studyroom.entity.Seat;
import com.example.studyroom.entity.Order;
import com.example.studyroom.entity.User;
import com.example.studyroom.entity.OperationLog;
import com.example.studyroom.entity.Admin;
import com.example.studyroom.mapper.SeatMapper;
import com.example.studyroom.mapper.OrderMapper;
import com.example.studyroom.mapper.UserMapper;
import com.example.studyroom.mapper.OperationLogMapper;
import com.example.studyroom.mapper.AdminMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 监控服务类
 */
@Service
public class MonitoringService {

    private static final Logger logger = LoggerFactory.getLogger(MonitoringService.class);

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Autowired
    private AdminMapper adminMapper;

    /**
     * 获取实时座位状态概览
     * 
     * @return 座位状态统计
     */
    public Map<String, Object> getRealTimeSeatOverview() {
        Map<String, Object> overview = new HashMap<>();
        try {
            // 获取所有座位
            List<Seat> allSeats = seatMapper.selectAll();

            int totalSeats = allSeats.size();
            int availableSeats = 0;
            int occupiedSeats = 0;
            int reservedSeats = 0;
            int disabledSeats = 0;

            // 按状态统计
            for (Seat seat : allSeats) {
                if (seat.getIsEnabled() == null || seat.getIsEnabled() != 1) {
                    disabledSeats++;
                } else {
                    switch (seat.getStatus()) {
                        case 0: // 空闲
                            availableSeats++;
                            break;
                        case 1: // 已预约
                            reservedSeats++;
                            break;
                        case 2: // 使用中
                            occupiedSeats++;
                            break;
                    }
                }
            }

            overview.put("totalSeats", totalSeats);
            overview.put("availableSeats", availableSeats);
            overview.put("occupiedSeats", occupiedSeats);
            overview.put("reservedSeats", reservedSeats);
            overview.put("disabledSeats", disabledSeats);
            int enabledSeats = totalSeats - disabledSeats;
            overview.put("utilizationRate",
                    enabledSeats > 0 ? Math.round((double) (occupiedSeats + reservedSeats) / enabledSeats * 100 * 100.0) / 100.0 : 0);
            overview.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            logger.info("获取实时座位概览: 总数={}, 可用={}, 占用={}, 预约={}, 禁用={}",
                    totalSeats, availableSeats, occupiedSeats, reservedSeats, disabledSeats);

        } catch (Exception e) {
            logger.error("获取实时座位概览失败: {}", e.getMessage(), e);
            overview.put("error", e.getMessage());
        }

        return overview;
    }

    /**
     * 获取当前在线用户统计
     * 
     * @return 在线用户统计
     */
    public Map<String, Object> getCurrentOnlineUsers() {
        Map<String, Object> onlineStats = new HashMap<>();
        try {
            // 查询当前正在使用的订单
            List<Order> currentOrders = orderMapper.selectCurrentOrders();

            int totalOnlineUsers = currentOrders.size();
            int usingUsers = 0;
            int reservedUsers = 0;

            for (Order order : currentOrders) {
                if (order.getStatus() == 1) {
                    reservedUsers++;
                } else if (order.getStatus() == 2) {
                    usingUsers++;
                }
            }

            onlineStats.put("totalOnlineUsers", totalOnlineUsers);
            onlineStats.put("usingUsers", usingUsers);
            onlineStats.put("reservedUsers", reservedUsers);
            onlineStats.put("timestamp",
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            logger.info("获取当前在线用户统计: 总数={}, 使用中={}, 预约中={}",
                    totalOnlineUsers, usingUsers, reservedUsers);

        } catch (Exception e) {
            logger.error("获取当前在线用户统计失败: {}", e.getMessage(), e);
            onlineStats.put("error", e.getMessage());
        }

        return onlineStats;
    }

    /**
     * 获取今日收入统计
     * 
     * @return 今日收入统计
     */
    public Map<String, Object> getTodayRevenue() {
        Map<String, Object> revenueStats = new HashMap<>();
        try {
            LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime todayEnd = todayStart.plusDays(1);

            // 查询今日的订单
            List<Order> todayOrders = orderMapper.selectOrdersByDateRange(todayStart, todayEnd);

            double totalRevenue = 0.0;
            double totalRefund = 0.0;
            int totalOrders = 0;
            int completedOrders = 0;
            int cancelledOrders = 0;

            for (Order order : todayOrders) {
                totalOrders++;

                // 只统计已完成(3)的订单收入（扣除退款）
                if (order.getStatus() == 3) {
                    if (order.getTotalAmount() != null) {
                        double amount = order.getTotalAmount().doubleValue();
                        double refund = order.getRefundAmount() != null ? order.getRefundAmount().doubleValue() : 0.0;
                        totalRevenue += (amount - refund);
                        totalRefund += refund;
                    }
                    completedOrders++;
                } else if (order.getStatus() == 4) {
                    cancelledOrders++;
                }

            }

            revenueStats.put("totalRevenue", totalRevenue);
            revenueStats.put("totalRefund", totalRefund);
            revenueStats.put("totalOrders", totalOrders);
            revenueStats.put("completedOrders", completedOrders);
            revenueStats.put("cancelledOrders", cancelledOrders);
            revenueStats.put("averageOrderValue", totalOrders > 0 ? totalRevenue / totalOrders : 0);
            revenueStats.put("date", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

            logger.info("获取今日收入统计: 总收入={}, 退款={}, 总订单={}, 完成={}, 取消={}",
                    totalRevenue, totalRefund, totalOrders, completedOrders, cancelledOrders);

        } catch (Exception e) {
            logger.error("获取今日收入统计失败: {}", e.getMessage(), e);
            revenueStats.put("error", e.getMessage());
        }

        return revenueStats;
    }

    /**
     * 获取本周收入统计
     * 
     * @return 本周收入统计
     */
    public Map<String, Object> getWeeklyRevenue() {
        Map<String, Object> weeklyStats = new HashMap<>();
        try {
            LocalDateTime weekStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
            // 获取本周一
            int dayOfWeek = weekStart.getDayOfWeek().getValue();
            weekStart = weekStart.minusDays(dayOfWeek - 1);

            LocalDateTime weekEnd = weekStart.plusDays(7);

            // 查询本周的订单
            List<Order> weekOrders = orderMapper.selectOrdersByDateRange(weekStart, weekEnd);

            Map<String, Double> dailyRevenue = new LinkedHashMap<>();
            double totalRevenue = 0.0;
            int totalOrders = 0;

            // 初始化每日收入
            for (int i = 0; i < 7; i++) {
                String date = weekStart.plusDays(i).format(DateTimeFormatter.ofPattern("MM-dd"));
                dailyRevenue.put(date, 0.0);
            }

            // 统计每日收入
            for (Order order : weekOrders) {
                totalOrders++;

                // 只统计已完成(3)的订单收入（扣除退款）
                if (order.getStatus() == 3) {
                    if (order.getTotalAmount() != null) {
                        String date = order.getCreateTime().format(DateTimeFormatter.ofPattern("MM-dd"));
                        double amount = order.getTotalAmount().doubleValue();
                        double refund = order.getRefundAmount() != null ? order.getRefundAmount().doubleValue() : 0.0;
                        double netAmount = amount - refund;
                        dailyRevenue.put(date, dailyRevenue.getOrDefault(date, 0.0) + netAmount);
                        totalRevenue += netAmount;
                    }
                }
            }

            weeklyStats.put("dailyRevenue", dailyRevenue);
            weeklyStats.put("totalRevenue", totalRevenue);
            weeklyStats.put("totalOrders", totalOrders);
            weeklyStats.put("averageDailyRevenue", totalRevenue / 7);
            weeklyStats.put("weekStart", weekStart.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            weeklyStats.put("weekEnd", weekEnd.minusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

            logger.info("获取本周收入统计: 总收入={}, 总订单={}", totalRevenue, totalOrders);

        } catch (Exception e) {
            logger.error("获取本周收入统计失败: {}", e.getMessage(), e);
            weeklyStats.put("error", e.getMessage());
        }

        return weeklyStats;
    }

    /**
     * 获取客流统计
     * 
     * @param days 统计天数
     * @return 客流统计
     */
    public Map<String, Object> getCustomerFlowStats(int days) {
        Map<String, Object> flowStats = new HashMap<>();
        try {
            LocalDateTime startDate = LocalDateTime.now().minusDays(days).withHour(0).withMinute(0).withSecond(0)
                    .withNano(0);
            LocalDateTime endDate = LocalDateTime.now();

            // 查询指定时间范围内的订单
            List<Order> orders = orderMapper.selectOrdersByDateRange(startDate, endDate);

            Map<String, Integer> dailyFlow = new LinkedHashMap<>();
            Set<Long> uniqueUsers = new HashSet<>();
            int totalVisits = 0;

            // 初始化每日客流
            for (int i = 0; i < days; i++) {
                String date = startDate.plusDays(i).format(DateTimeFormatter.ofPattern("MM-dd"));
                dailyFlow.put(date, 0);
            }

            // 统计每日客流（排除已取消订单）
            for (Order order : orders) {
                if (order.getStatus() == 4) continue; // 跳过已取消订单
                String date = order.getCreateTime().format(DateTimeFormatter.ofPattern("MM-dd"));
                if (dailyFlow.containsKey(date)) {
                    dailyFlow.put(date, dailyFlow.get(date) + 1);
                }
                uniqueUsers.add(order.getUserId());
                totalVisits++;
            }

            flowStats.put("dailyFlow", dailyFlow);
            flowStats.put("totalVisits", totalVisits);
            flowStats.put("uniqueUsers", uniqueUsers.size());
            flowStats.put("averageDailyVisits", totalVisits / days);
            flowStats.put("days", days);
            flowStats.put("startDate", startDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            flowStats.put("endDate", endDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

            logger.info("获取客流统计: 总访问={}, 独立用户={}, 天数={}", totalVisits, uniqueUsers.size(), days);

        } catch (Exception e) {
            logger.error("获取客流统计失败: {}", e.getMessage(), e);
            flowStats.put("error", e.getMessage());
        }

        return flowStats;
    }

    /**
     * 获取热门座位统计
     * 
     * @param days 统计天数
     * @return 热门座位统计
     */
    public Map<String, Object> getPopularSeatsStats(int days) {
        Map<String, Object> popularStats = new HashMap<>();
        try {
            LocalDateTime startDate = LocalDateTime.now().minusDays(days).withHour(0).withMinute(0).withSecond(0)
                    .withNano(0);
            LocalDateTime endDate = LocalDateTime.now();

            // 查询指定时间范围内的订单
            List<Order> orders = orderMapper.selectOrdersByDateRange(startDate, endDate);

            Map<Long, Integer> seatUsageCount = new HashMap<>();
            Map<Long, Double> seatRevenue = new HashMap<>();

            // 统计座位使用次数和收入
            for (Order order : orders) {
                if (order.getStatus() >= 1 && order.getStatus() <= 3) { // 统一统计已支付/使用中/已完成
                    Long seatId = order.getSeatId();
                    seatUsageCount.put(seatId, seatUsageCount.getOrDefault(seatId, 0) + 1);

                    if (order.getTotalAmount() != null) {
                        double amount = order.getTotalAmount().doubleValue();
                        double refund = order.getRefundAmount() != null ? order.getRefundAmount().doubleValue() : 0.0;
                        seatRevenue.put(seatId,
                                seatRevenue.getOrDefault(seatId, 0.0) + (amount - refund));
                    }
                }
            }

            // 获取座位信息并排序
            List<Map<String, Object>> popularSeats = new ArrayList<>();
            for (Map.Entry<Long, Integer> entry : seatUsageCount.entrySet()) {
                Long seatId = entry.getKey();
                Seat seat = seatMapper.selectById(seatId);
                if (seat != null) {
                    Map<String, Object> seatStats = new HashMap<>();
                    seatStats.put("seatId", seatId);
                    seatStats.put("seatNumber", seat.getSeatNumber());
                    seatStats.put("seatName", seat.getSeatName());
                    seatStats.put("usageCount", entry.getValue());
                    seatStats.put("revenue", seatRevenue.getOrDefault(seatId, 0.0));
                    popularSeats.add(seatStats);
                }
            }

            // 按使用次数排序
            popularSeats.sort((a, b) -> Integer.compare((Integer) b.get("usageCount"), (Integer) a.get("usageCount")));

            popularStats.put("popularSeats", popularSeats);
            popularStats.put("totalSeats", popularSeats.size());
            popularStats.put("days", days);

            logger.info("获取热门座位统计: 统计座位数={}, 天数={}", popularSeats.size(), days);

        } catch (Exception e) {
            logger.error("获取热门座位统计失败: {}", e.getMessage(), e);
            popularStats.put("error", e.getMessage());
        }

        return popularStats;
    }

    /**
     * 获取系统健康状态
     * 
     * @return 系统健康状态
     */
    public Map<String, Object> getSystemHealth() {
        Map<String, Object> health = new HashMap<>();
        try {
            // 检查数据库连接
            boolean dbConnected = true;
            try {
                seatMapper.selectAll();
            } catch (Exception e) {
                dbConnected = false;
            }

            // 检查过期订单数量
            List<Order> expiredOrders = orderMapper.selectExpiredOrders(LocalDateTime.now());

            // 检查系统时间
            LocalDateTime systemTime = LocalDateTime.now();

            health.put("databaseConnected", dbConnected);
            health.put("expiredOrdersCount", expiredOrders.size());
            health.put("systemTime", systemTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            health.put("status", dbConnected ? "healthy" : "unhealthy");
            health.put("timestamp", systemTime);

            logger.info("获取系统健康状态: 数据库连接={}, 过期订单={}", dbConnected, expiredOrders.size());

        } catch (Exception e) {
            logger.error("获取系统健康状态失败: {}", e.getMessage(), e);
            health.put("error", e.getMessage());
            health.put("status", "error");
        }

        return health;
    }

    /**
     * 获取本月收入统计
     */
    public Map<String, Object> getMonthlyRevenue() {
        Map<String, Object> monthlyStats = new HashMap<>();
        try {
            LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime monthEnd = LocalDateTime.now();

            List<Order> monthOrders = orderMapper.selectOrdersByDateRange(monthStart, monthEnd);

            double totalRevenue = 0.0;
            int completedOrders = 0;

            for (Order order : monthOrders) {
                if (order.getStatus() == 3 && order.getTotalAmount() != null) {
                    double amount = order.getTotalAmount().doubleValue();
                    double refund = order.getRefundAmount() != null ? order.getRefundAmount().doubleValue() : 0.0;
                    totalRevenue += (amount - refund);
                    completedOrders++;
                }
            }

            // 上月同期用于环比计算
            LocalDateTime prevMonthStart = monthStart.minusMonths(1);
            LocalDateTime prevMonthEnd = prevMonthStart.plusDays(monthEnd.getDayOfMonth() - 1);
            List<Order> prevOrders = orderMapper.selectOrdersByDateRange(prevMonthStart, prevMonthEnd);
            double prevRevenue = 0.0;
            for (Order order : prevOrders) {
                if (order.getStatus() == 3 && order.getTotalAmount() != null) {
                    double amount = order.getTotalAmount().doubleValue();
                    double refund = order.getRefundAmount() != null ? order.getRefundAmount().doubleValue() : 0.0;
                    prevRevenue += (amount - refund);
                }
            }

            double comparisonPercent = 0.0;
            String comparisonTrend = "neutral";
            if (prevRevenue > 0) {
                comparisonPercent = Math.round((totalRevenue - prevRevenue) / prevRevenue * 100 * 100.0) / 100.0;
                comparisonTrend = comparisonPercent >= 0 ? "up" : "down";
            } else if (totalRevenue > 0) {
                comparisonPercent = 100.0;
                comparisonTrend = "up";
            }

            monthlyStats.put("totalRevenue", totalRevenue);
            monthlyStats.put("completedOrders", completedOrders);
            monthlyStats.put("comparisonPercent", comparisonPercent);
            monthlyStats.put("comparisonTrend", comparisonTrend);
            monthlyStats.put("prevRevenue", prevRevenue);

            logger.info("获取本月收入统计: 总收入={}, 完成订单={}, 环比={}%", totalRevenue, completedOrders, comparisonPercent);

        } catch (Exception e) {
            logger.error("获取本月收入统计失败: {}", e.getMessage(), e);
            monthlyStats.put("error", e.getMessage());
        }
        return monthlyStats;
    }

    /**
     * 获取最近操作活动
     */
    public List<Map<String, Object>> getRecentActivities(int limit) {
        List<Map<String, Object>> activities = new ArrayList<>();
        try {
            List<OperationLog> logs = operationLogMapper.selectPage(0, limit);
            for (OperationLog log : logs) {
                Map<String, Object> activity = new HashMap<>();
                activity.put("id", log.getId());
                activity.put("operation", log.getOperation());
                activity.put("description", log.getDescription());
                activity.put("time", log.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

                // 关联管理员信息
                String adminName = "未知管理员";
                if (log.getAdminId() != null) {
                    try {
                        Admin admin = adminMapper.selectById(log.getAdminId());
                        if (admin != null) {
                            adminName = admin.getRealName() != null ? admin.getRealName() : admin.getUsername();
                        }
                    } catch (Exception ignored) {}
                }
                activity.put("adminName", adminName);

                String op = log.getOperation() != null ? log.getOperation() : "";
                if (op.contains("登录") || op.contains("注册")) {
                    activity.put("type", "user");
                } else if (op.contains("订单") || op.contains("预约") || op.contains("释放")) {
                    activity.put("type", "order");
                } else {
                    activity.put("type", "system");
                }
                activities.add(activity);
            }
        } catch (Exception e) {
            logger.error("获取最近活动失败: {}", e.getMessage(), e);
        }
        return activities;
    }
}
