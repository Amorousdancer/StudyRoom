package com.example.studyroom.service;

import com.example.studyroom.entity.Order;
import com.example.studyroom.entity.PackageInfo;
import com.example.studyroom.entity.Seat;
import com.example.studyroom.entity.User;
import com.example.studyroom.mapper.OrderMapper;
import com.example.studyroom.mapper.PackageMapper;
import com.example.studyroom.mapper.SeatMapper;
import com.example.studyroom.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 座位预约服务类
 */
@Service
public class SeatReservationService {

    private static final Logger logger = LoggerFactory.getLogger(SeatReservationService.class);

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PackageMapper packageMapper;

    @Autowired
    private NotificationService notificationService;

    /**
     * 预约座位
     * 
     * @param userId          用户ID
     * @param seatId          座位ID
     * @param packageId       套餐ID
     * @param reservationTime 预约时间（可选，默认为当前时间）
     * @return 预约结果
     */
    @Transactional(rollbackFor = Exception.class)
    public ReservationResult reserveSeat(Long userId, Long seatId, Long packageId, LocalDateTime reservationTime) {
        logger.info("开始预约座位，用户ID: {}, 座位ID: {}, 套餐ID: {}", userId, seatId, packageId);

        User user = userMapper.selectByIdForUpdate(userId);
        if (user == null) {
            throw new ReservationException("用户不存在");
        }
        if (user.getStatus() != 1) {
            throw new ReservationException("用户状态异常，无法预约");
        }

        Seat seat = seatMapper.selectByIdForUpdate(seatId);
        if (seat == null) {
            throw new ReservationException("座位不存在");
        }
        if (seat.getIsEnabled() == null || seat.getIsEnabled() != 1) {
            throw new ReservationException("座位已禁用，无法预约");
        }

        if (seat.getStatus() == 1) {
            throw new ReservationException("座位已被预约，无法预约");
        }
        if (seat.getStatus() == 2) {
            throw new ReservationException("座位使用中，无法预约");
        }

        Order currentOrder = orderMapper.selectCurrentOrderByUserId(userId);
        if (currentOrder != null) {
            throw new ReservationException("用户已有正在使用的订单，请先结束当前订单");
        }

        Order seatOrder = orderMapper.selectCurrentOrderBySeatId(seatId);
        if (seatOrder != null) {
            throw new ReservationException("座位已被其他用户预约");
        }

        PackageInfo packageInfo = packageMapper.selectById(packageId);
        if (packageInfo == null) {
            throw new ReservationException("套餐不存在");
        }
        if (packageInfo.getIsEnabled() == null || packageInfo.getIsEnabled() != 1) {
            throw new ReservationException("套餐已禁用，无法预约");
        }

        BigDecimal totalAmount = packageInfo.getPrice();

        if (packageInfo.getDiscount() != null && packageInfo.getDiscount().compareTo(BigDecimal.ONE) != 0) {
            totalAmount = totalAmount.multiply(packageInfo.getDiscount());
        }

        int deductResult = userMapper.deductBalanceAtomic(userId, totalAmount);
        if (deductResult <= 0) {
            throw new ReservationException("用户余额不足或扣款失败");
        }

        if (reservationTime == null) {
            reservationTime = LocalDateTime.now();
        }

        int RESERVATION_TIMEOUT_MINUTES = 15;

        Order order = new Order();
        order.setOrderNumber("ORD" + System.currentTimeMillis());
        order.setUserId(userId);
        order.setSeatId(seatId);
        order.setPackageId(packageId);
        order.setTotalAmount(totalAmount);
        order.setStatus(1);
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        order.setStartTime(null);
        order.setEndTime(null);
        order.setReservationExpireTime(reservationTime.plusMinutes(RESERVATION_TIMEOUT_MINUTES));
        order.setActualEndTime(null);
        order.setActualDurationMinutes(0);
        order.setPaymentTime(LocalDateTime.now());

        int orderResult = orderMapper.insert(order);
        if (orderResult <= 0) {
            throw new ReservationException("创建订单失败");
        }

        seat.setStatus(1);
        seat.setUpdateTime(LocalDateTime.now());
        int seatUpdateResult = seatMapper.update(seat);
        if (seatUpdateResult <= 0) {
            throw new ReservationException("更新座位状态失败");
        }

        notificationService.sendSeatReservedNotification(order);

        logger.info("座位预约成功，订单号: {}", order.getOrderNumber());
        return ReservationResult.success("座位预约成功", seat, reservationTime);
    }

    public static class ReservationException extends RuntimeException {
        public ReservationException(String message) {
            super(message);
        }
    }

    /**
     * 取消预约
     *
     * @param userId 用户ID
     * @param seatId 座位ID
     * @return 取消结果
     */
    @Transactional(rollbackFor = Exception.class)
    public ReservationResult cancelReservation(Long userId, Long seatId) {
        logger.info("开始取消预约，用户ID: {}, 座位ID: {}", userId, seatId);

        User user = userMapper.selectByIdForUpdate(userId);
        if (user == null) {
            throw new ReservationException("用户不存在");
        }

        Order currentOrder = orderMapper.selectCurrentOrderByUserId(userId);
        if (currentOrder == null) {
            throw new ReservationException("用户没有正在使用的订单");
        }

        if (!currentOrder.getSeatId().equals(seatId)) {
            throw new ReservationException("订单与座位不匹配");
        }

        Seat seat = seatMapper.selectByIdForUpdate(seatId);
        if (seat == null) {
            throw new ReservationException("座位不存在");
        }

        BigDecimal refundAmount = calculateRefundAmount(currentOrder);

        if (refundAmount.compareTo(BigDecimal.ZERO) > 0) {
            int addResult = userMapper.addBalanceAtomic(userId, refundAmount);
            if (addResult <= 0) {
                throw new ReservationException("退款失败");
            }
            // 记录退款金额到订单
            orderMapper.updateRefundAmount(currentOrder.getId(), refundAmount);
            logger.info("取消预约退款成功，用户ID: {}, 退款金额: {}", userId, refundAmount);
        }

        int updateResult = orderMapper.updateStatusWithOptimisticLock(
            currentOrder.getId(),
            currentOrder.getStatus(),
            4,
            currentOrder.getVersion()
        );
        if (updateResult <= 0) {
            throw new ReservationException("订单状态已改变，取消失败");
        }

        seat.setStatus(0);
        seat.setUpdateTime(LocalDateTime.now());
        seatMapper.update(seat);

        String message = refundAmount.compareTo(BigDecimal.ZERO) > 0
                ? "预约取消成功，已退款 ¥" + refundAmount
                : "预约取消成功";
        logger.info("取消预约成功，用户ID: {}, 座位ID: {}", userId, seatId);
        return ReservationResult.success(message, seat, null);
    }

    /**
     * 计算退款金额 - 阶梯退款规则
     * 规则：
     * 1. 未开始使用（状态=1已支付）：全额退款
     * 2. 已开始使用（状态=2使用中）- 阶梯退款：
     *    - 使用 < 30分钟：收取最低费用 ¥10（防止恶意占用）
     *    - 30分钟 ≤ 使用 < 套餐50%：收取 50% 最低消费
     *    - 使用 ≥ 套餐50%：按实际使用时间比例退款
     *    - 使用 ≥ 套餐100%：不退款
     *
     * @param order 订单
     * @return 退款金额
     */
    public BigDecimal calculateRefundAmount(Order order) {
        logger.info("开始计算退款金额，订单ID: {}, 状态: {}, 总金额: {}",
                order.getId(), order.getStatus(), order.getTotalAmount());

        if (order.getTotalAmount() == null) {
            logger.warn("订单金额为null，不退款");
            return BigDecimal.ZERO;
        }

        // 订单状态：1-已支付（未开始使用），2-使用中
        if (order.getStatus() == 1) {
            // 未开始使用，全额退款（预约机制保持不变）
            logger.info("订单状态=1（已支付），全额退款: {}", order.getTotalAmount());
            return order.getTotalAmount();
        } else if (order.getStatus() == 2) {
            // 已开始使用，应用阶梯退款规则
            LocalDateTime actualStartTime = order.getActualEndTime();
            LocalDateTime now = LocalDateTime.now();

            logger.info("订单状态=2（使用中），实际开始时间: {}, 当前时间: {}",
                    actualStartTime, now);

            if (actualStartTime == null) {
                // 没有实际开始时间，全额退款
                logger.warn("实际开始时间为null，全额退款");
                return order.getTotalAmount();
            }

            // 计算已使用时长（分钟）：优先使用已设置的 actualDurationMinutes，避免重复计算和时间差
            long usedMinutes;
            if (order.getActualDurationMinutes() != null && order.getActualDurationMinutes() > 0) {
                usedMinutes = order.getActualDurationMinutes();
            } else {
                usedMinutes = java.time.Duration.between(actualStartTime, now).toMinutes();
            }

            // 获取套餐时长
            PackageInfo packageInfo = packageMapper.selectById(order.getPackageId());
            if (packageInfo == null) {
                logger.error("套餐不存在，套餐ID: {}", order.getPackageId());
                return BigDecimal.ZERO;
            }

            int totalMinutes = packageInfo.getDurationMinutes();
            BigDecimal totalAmount = order.getTotalAmount();

            logger.info("使用时长: {}分钟, 套餐总时长: {}分钟, 订单金额: {}",
                    usedMinutes, totalMinutes, totalAmount);

            // 阶梯1：使用时间 >= 套餐时长，不退款
            if (usedMinutes >= totalMinutes) {
                logger.info("使用时长超过或等于套餐时长，不退款");
                return BigDecimal.ZERO;
            }

            // 阶梯2：使用时间 >= 套餐50%，按实际使用时间比例退款
            long halfPackageMinutes = totalMinutes / 2;
            if (usedMinutes >= halfPackageMinutes) {
                // 计算剩余分钟数和退款比例
                long remainingMinutes = totalMinutes - usedMinutes;
                BigDecimal refundRatio = new BigDecimal(remainingMinutes)
                        .divide(new BigDecimal(totalMinutes), 4, java.math.RoundingMode.HALF_UP);
                BigDecimal refundAmount = totalAmount.multiply(refundRatio)
                        .setScale(2, java.math.RoundingMode.HALF_UP);

                logger.info("阶梯退款(≥50%): 剩余时长: {}分钟, 退款比例: {}, 退款金额: {}",
                        remainingMinutes, refundRatio, refundAmount);
                return refundAmount;
            }

            // 阶梯3：30分钟 ≤ 使用时间 < 套餐50%，收取50%最低消费
            if (usedMinutes >= 30) {
                BigDecimal refundAmount = totalAmount.multiply(new BigDecimal("0.5"))
                        .setScale(2, java.math.RoundingMode.HALF_UP);

                logger.info("阶梯退款(30分钟-50%): 使用时长: {}分钟, 退50%费用: {}",
                        usedMinutes, refundAmount);
                return refundAmount;
            }

            // 阶梯4：使用时间 < 30分钟，收取最低费用（取 ¥10 和套餐价50% 的较小值，保护低价套餐）
            BigDecimal maxMinimumCharge = new BigDecimal("10.00");
            BigDecimal proportionalMinimum = totalAmount.multiply(new BigDecimal("0.5"))
                    .setScale(2, java.math.RoundingMode.HALF_UP);
            BigDecimal minimumCharge = maxMinimumCharge.min(proportionalMinimum);
            BigDecimal refundAmount = totalAmount.subtract(minimumCharge)
                    .setScale(2, java.math.RoundingMode.HALF_UP);

            logger.info("阶梯退款(<30分钟): 使用时长: {}分钟, 最低费用: {}, 退款金额: {}",
                    usedMinutes, minimumCharge, refundAmount);
            return refundAmount;
        }

        // 其他状态不退款
        logger.info("订单状态={}，不退款", order.getStatus());
        return BigDecimal.ZERO;
    }

    /**
     * 开始使用座位
     *
     * @param userId 用户ID
     * @param seatId 座位ID
     * @return 开始使用结果
     */
    @Transactional(rollbackFor = Exception.class)
    public ReservationResult startUsingSeat(Long userId, Long seatId) {
        logger.info("开始使用座位，用户ID: {}, 座位ID: {}", userId, seatId);

        User user = userMapper.selectByIdForUpdate(userId);
        if (user == null) {
            throw new ReservationException("用户不存在");
        }

        Order currentOrder = orderMapper.selectCurrentOrderByUserId(userId);
        if (currentOrder == null) {
            throw new ReservationException("用户没有正在使用的订单");
        }

        if (!currentOrder.getSeatId().equals(seatId)) {
            throw new ReservationException("订单与座位不匹配");
        }

        if (currentOrder.getStatus() != 1) {
            throw new ReservationException("订单状态异常，无法开始使用");
        }

        LocalDateTime now = LocalDateTime.now();
        if (currentOrder.getReservationExpireTime() != null && now.isAfter(currentOrder.getReservationExpireTime())) {
            throw new ReservationException("预约已过期，请重新预约");
        }

        Seat seat = seatMapper.selectByIdForUpdate(seatId);
        if (seat == null) {
            throw new ReservationException("座位不存在");
        }

        PackageInfo packageInfo = packageMapper.selectById(currentOrder.getPackageId());
        if (packageInfo == null) {
            throw new ReservationException("套餐信息异常");
        }

        LocalDateTime actualStartTime = now;
        LocalDateTime newEndTime = actualStartTime.plusMinutes(packageInfo.getDurationMinutes());

        logger.info("🕐 更新订单时间信息：");
        logger.info("   实际开始时间: {}", actualStartTime);
        logger.info("   套餐时长: {} 分钟", packageInfo.getDurationMinutes());
        logger.info("   新的结束时间: {}", newEndTime);
        logger.info("   实际开始时间存储在 actualEndTime 字段");

        currentOrder.setStatus(2);
        currentOrder.setStartTime(actualStartTime);
        currentOrder.setEndTime(newEndTime);
        currentOrder.setActualEndTime(actualStartTime); // 存储实际开始时间
        currentOrder.setUpdateTime(now);

        int updateResult = orderMapper.updateWithVersion(currentOrder);
        if (updateResult <= 0) {
            throw new ReservationException("订单状态已改变，开始使用失败");
        }

        seat.setStatus(2);
        seat.setUpdateTime(LocalDateTime.now());
        seatMapper.update(seat);

        notificationService.sendSeatUsageStartedNotification(currentOrder);
        logger.info("开始使用座位成功，用户ID: {}, 座位ID: {}", userId, seatId);
        return ReservationResult.success("开始使用座位成功", seat, LocalDateTime.now());
    }

    @Transactional(rollbackFor = Exception.class)
    public ReservationResult endUsingSeat(Long userId, Long seatId) {
        logger.info("结束使用座位，用户ID: {}, 座位ID: {}", userId, seatId);

        User user = userMapper.selectByIdForUpdate(userId);
        if (user == null) {
            throw new ReservationException("用户不存在");
        }

        Order currentOrder = orderMapper.selectCurrentOrderByUserId(userId);
        if (currentOrder == null) {
            throw new ReservationException("用户没有正在使用的订单");
        }

        if (!currentOrder.getSeatId().equals(seatId)) {
            throw new ReservationException("订单与座位不匹配");
        }

        if (currentOrder.getStatus() != 2) {
            throw new ReservationException("订单状态异常，无法结束使用");
        }

        Seat seat = seatMapper.selectByIdForUpdate(seatId);
        if (seat == null) {
            throw new ReservationException("座位不存在");
        }

        // 计算实际使用时长
        LocalDateTime actualStartTime = currentOrder.getActualEndTime();

        // 降级方案：如果actualEndTime为null，使用startTime作为实际开始时间
        if (actualStartTime == null && currentOrder.getStartTime() != null) {
            logger.warn("⚠️ actualEndTime为null，使用startTime作为实际开始时间");
            actualStartTime = currentOrder.getStartTime();
            currentOrder.setActualEndTime(actualStartTime);
        }

        LocalDateTime now = LocalDateTime.now();
        int actualDurationMinutes = 0;

        if (actualStartTime != null) {
            actualDurationMinutes = (int) java.time.Duration.between(actualStartTime, now).toMinutes();
        }

        currentOrder.setActualDurationMinutes(actualDurationMinutes);
        currentOrder.setUpdateTime(now);

        BigDecimal refundAmount = calculateRefundAmount(currentOrder);

        if (refundAmount.compareTo(BigDecimal.ZERO) > 0) {
            int addResult = userMapper.addBalanceAtomic(userId, refundAmount);
            if (addResult <= 0) {
                throw new ReservationException("退款失败");
            }
            // 记录退款金额到订单
            orderMapper.updateRefundAmount(currentOrder.getId(), refundAmount);
            logger.info("结束使用退款，用户ID: {}, 退款金额: {}", userId, refundAmount);
        }

        int updateResult = orderMapper.updateStatusWithOptimisticLock(
            currentOrder.getId(),
            2,
            3,
            currentOrder.getVersion()
        );
        if (updateResult <= 0) {
            throw new ReservationException("订单状态已改变，结束使用失败");
        }

        seat.setStatus(0);
        seat.setUpdateTime(LocalDateTime.now());
        seatMapper.update(seat);

        notificationService.sendSeatUsageEndedNotification(currentOrder);

        String message = refundAmount.compareTo(BigDecimal.ZERO) > 0
                ? "结束使用成功，已退款 ¥" + refundAmount
                : "结束使用成功";
        logger.info("结束使用座位成功，用户ID: {}, 座位ID: {}", userId, seatId);
        return ReservationResult.success(message, seat, LocalDateTime.now());
    }

    /**
     * 获取用户当前预约的座位
     * 
     * @param userId 用户ID
     * @return 座位信息
     */
    public Seat getUserCurrentSeat(Long userId) {
        try {
            Order currentOrder = orderMapper.selectCurrentOrderByUserId(userId);
            if (currentOrder != null) {
                return seatMapper.selectById(currentOrder.getSeatId());
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取座位当前使用状态
     * 
     * @param seatId 座位ID
     * @return 座位状态信息
     */
    public SeatStatusInfo getSeatStatus(Long seatId) {
        try {
            Seat seat = seatMapper.selectById(seatId);
            if (seat == null) {
                return null;
            }

            Order currentOrder = orderMapper.selectCurrentOrderBySeatId(seatId);
            SeatStatusInfo statusInfo = new SeatStatusInfo();
            statusInfo.setSeat(seat);
            statusInfo.setCurrentOrder(currentOrder);
            statusInfo.setIsOccupied(currentOrder != null);

            if (currentOrder != null) {
                statusInfo.setUserId(currentOrder.getUserId());
                statusInfo.setStartTime(currentOrder.getStartTime());
                statusInfo.setEndTime(currentOrder.getEndTime());
            }

            return statusInfo;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取所有座位的状态
     * 
     * @return 座位状态列表
     */
    public List<SeatStatusInfo> getAllSeatsStatus() {
        try {
            List<Seat> seats = seatMapper.selectAll();
            return seats.stream()
                    .map(seat -> getSeatStatus(seat.getId()))
                    .filter(statusInfo -> statusInfo != null)
                    .collect(java.util.stream.Collectors.toList());
        } catch (Exception e) {
            return java.util.Collections.emptyList();
        }
    }

    /**
     * 预约结果类
     */
    public static class ReservationResult {
        private boolean success;
        private String message;
        private Seat seat;
        private LocalDateTime time;

        private ReservationResult(boolean success, String message, Seat seat, LocalDateTime time) {
            this.success = success;
            this.message = message;
            this.seat = seat;
            this.time = time;
        }

        public static ReservationResult success(String message, Seat seat, LocalDateTime time) {
            return new ReservationResult(true, message, seat, time);
        }

        public static ReservationResult failure(String message) {
            return new ReservationResult(false, message, null, null);
        }

        // Getters
        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public Seat getSeat() {
            return seat;
        }

        public LocalDateTime getTime() {
            return time;
        }
    }

    /**
     * 座位状态信息类
     */
    public static class SeatStatusInfo {
        private Seat seat;
        private Order currentOrder;
        private boolean isOccupied;
        private Long userId;
        private LocalDateTime startTime;
        private LocalDateTime endTime;

        // Getters and Setters
        public Seat getSeat() {
            return seat;
        }

        public void setSeat(Seat seat) {
            this.seat = seat;
        }

        public Order getCurrentOrder() {
            return currentOrder;
        }

        public void setCurrentOrder(Order currentOrder) {
            this.currentOrder = currentOrder;
        }

        public boolean isOccupied() {
            return isOccupied;
        }

        public void setIsOccupied(boolean isOccupied) {
            this.isOccupied = isOccupied;
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public LocalDateTime getStartTime() {
            return startTime;
        }

        public void setStartTime(LocalDateTime startTime) {
            this.startTime = startTime;
        }

        public LocalDateTime getEndTime() {
            return endTime;
        }

        public void setEndTime(LocalDateTime endTime) {
            this.endTime = endTime;
        }
    }
}
