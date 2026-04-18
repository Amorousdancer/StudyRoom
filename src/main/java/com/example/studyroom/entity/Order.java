package com.example.studyroom.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 */
public class Order {
    
    private Long id;
    private String orderNumber;
    private Long userId;
    private Long seatId;
    private Long packageId;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private Integer status;
    private Integer paymentMethod;
    private LocalDateTime paymentTime;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime actualEndTime;
    private LocalDateTime reservationExpireTime;
    private Integer actualDurationMinutes;
    private BigDecimal refundAmount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    private Integer version;
    
    // 关联对象
    private User user;
    private Seat seat;
    private PackageInfo packageInfo;
    
    // 订单状态常量
    public static final int STATUS_PENDING = 0;      // 待支付
    public static final int STATUS_PAID = 1;         // 已支付
    public static final int STATUS_USING = 2;        // 使用中
    public static final int STATUS_COMPLETED = 3;    // 已完成
    public static final int STATUS_CANCELLED = 4;    // 已取消
    public static final int STATUS_REFUNDED = 5;     // 已退款
    
    // 支付方式常量
    public static final int PAYMENT_WECHAT = 1;      // 微信支付
    public static final int PAYMENT_ALIPAY = 2;      // 支付宝
    public static final int PAYMENT_BALANCE = 3;     // 余额支付
    
    // 构造函数
    public Order() {}
    
    public Order(String orderNumber, Long userId, Long seatId, Long packageId, BigDecimal totalAmount) {
        this.orderNumber = orderNumber;
        this.userId = userId;
        this.seatId = seatId;
        this.packageId = packageId;
        this.totalAmount = totalAmount;
        this.paidAmount = BigDecimal.ZERO;
        this.status = STATUS_PENDING;
    }
    
    // Getter和Setter方法
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getOrderNumber() {
        return orderNumber;
    }
    
    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public Long getSeatId() {
        return seatId;
    }
    
    public void setSeatId(Long seatId) {
        this.seatId = seatId;
    }
    
    public Long getPackageId() {
        return packageId;
    }
    
    public void setPackageId(Long packageId) {
        this.packageId = packageId;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public BigDecimal getPaidAmount() {
        return paidAmount;
    }
    
    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public Integer getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(Integer paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public LocalDateTime getPaymentTime() {
        return paymentTime;
    }
    
    public void setPaymentTime(LocalDateTime paymentTime) {
        this.paymentTime = paymentTime;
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
    
    public LocalDateTime getActualEndTime() {
        return actualEndTime;
    }
    
    public void setActualEndTime(LocalDateTime actualEndTime) {
        this.actualEndTime = actualEndTime;
    }
    
    public LocalDateTime getReservationExpireTime() {
        return reservationExpireTime;
    }
    
    public void setReservationExpireTime(LocalDateTime reservationExpireTime) {
        this.reservationExpireTime = reservationExpireTime;
    }
    
    public Integer getActualDurationMinutes() {
        return actualDurationMinutes;
    }
    
    public void setActualDurationMinutes(Integer actualDurationMinutes) {
        this.actualDurationMinutes = actualDurationMinutes;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Seat getSeat() {
        return seat;
    }
    
    public void setSeat(Seat seat) {
        this.seat = seat;
    }
    
    public PackageInfo getPackageInfo() {
        return packageInfo;
    }
    
    public void setPackageInfo(PackageInfo packageInfo) {
        this.packageInfo = packageInfo;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
    
    /**
     * 获取状态描述
     */
    public String getStatusDescription() {
        switch (status) {
            case STATUS_PENDING: return "待支付";
            case STATUS_PAID: return "已支付";
            case STATUS_USING: return "使用中";
            case STATUS_COMPLETED: return "已完成";
            case STATUS_CANCELLED: return "已取消";
            case STATUS_REFUNDED: return "已退款";
            default: return "未知状态";
        }
    }
    
    /**
     * 获取支付方式描述
     */
    public String getPaymentMethodDescription() {
        if (paymentMethod == null) return "未支付";
        switch (paymentMethod) {
            case PAYMENT_WECHAT: return "微信支付";
            case PAYMENT_ALIPAY: return "支付宝";
            case PAYMENT_BALANCE: return "余额支付";
            default: return "未知支付方式";
        }
    }
    
    /**
     * 检查订单是否可以取消
     */
    public boolean canCancel() {
        return status == STATUS_PENDING || status == STATUS_PAID;
    }
    
    /**
     * 检查订单是否可以退款
     */
    public boolean canRefund() {
        return status == STATUS_PAID || status == STATUS_USING;
    }
    
    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", orderNumber='" + orderNumber + '\'' +
                ", userId=" + userId +
                ", seatId=" + seatId +
                ", packageId=" + packageId +
                ", totalAmount=" + totalAmount +
                ", status=" + status +
                ", createTime=" + createTime +
                '}';
    }
}
