package com.example.studyroom.mapper;

import com.example.studyroom.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 订单Mapper接口
 */
@Mapper
public interface OrderMapper {
    
    /**
     * 插入订单
     * @param order 订单对象
     * @return 影响行数
     */
    int insert(Order order);
    
    /**
     * 根据ID删除订单
     * @param id 订单ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 更新订单
     * @param order 订单对象
     * @return 影响行数
     */
    int update(Order order);
    
    /**
     * 根据ID查询订单
     * @param id 订单ID
     * @return 订单对象
     */
    Order selectById(@Param("id") Long id);
    
    /**
     * 根据订单号查询订单
     * @param orderNumber 订单号
     * @return 订单对象
     */
    Order selectByOrderNumber(@Param("orderNumber") String orderNumber);
    
    /**
     * 查询所有订单
     * @return 订单列表
     */
    List<Order> selectAll();
    
    /**
     * 根据用户ID查询订单
     * @param userId 用户ID
     * @return 订单列表
     */
    List<Order> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据座位ID查询订单
     * @param seatId 座位ID
     * @return 订单列表
     */
    List<Order> selectBySeatId(@Param("seatId") Long seatId);
    
    /**
     * 根据状态查询订单
     * @param status 订单状态
     * @return 订单列表
     */
    List<Order> selectByStatus(@Param("status") Integer status);
    
    /**
     * 分页查询订单
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 订单列表
     */
    List<Order> selectByPage(@Param("offset") int offset, @Param("limit") int limit);
    
    /**
     * 统计订单总数
     * @return 总数
     */
    int count();
    
    /**
     * 根据用户ID和状态查询订单
     * @param userId 用户ID
     * @param status 订单状态
     * @return 订单列表
     */
    List<Order> selectByUserIdAndStatus(@Param("userId") Long userId, @Param("status") Integer status);
    
    /**
     * 查询用户当前正在使用的订单
     * @param userId 用户ID
     * @return 订单对象
     */
    Order selectCurrentOrderByUserId(@Param("userId") Long userId);
    
    /**
     * 查询座位当前正在使用的订单
     * @param seatId 座位ID
     * @return 订单对象
     */
    Order selectCurrentOrderBySeatId(@Param("seatId") Long seatId);
    
    /**
     * 查询过期的订单
     * @param currentTime 当前时间
     * @return 订单列表
     */
    List<Order> selectExpiredOrders(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 更新订单状态
     * @param id 订单ID
     * @param status 新状态
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    /**
     * 更新订单结束时间
     * @param id 订单ID
     * @param endTime 结束时间
     * @param actualDurationMinutes 实际使用时长
     * @return 影响行数
     */
    int updateEndTime(@Param("id") Long id, @Param("endTime") LocalDateTime endTime, @Param("actualDurationMinutes") Integer actualDurationMinutes);
    
    /**
     * 根据时间范围查询订单
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单列表
     */
    List<Order> selectByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计用户订单数量
     * @param userId 用户ID
     * @return 订单数量
     */
    int countByUserId(@Param("userId") Long userId);
    
    /**
     * 统计用户消费金额
     * @param userId 用户ID
     * @return 消费金额
     */
    Double sumAmountByUserId(@Param("userId") Long userId);
    
    /**
     * 查询即将过期的订单
     * @param warningTime 警告时间
     * @return 即将过期的订单列表
     */
    List<Order> selectOrdersExpiringSoon(@Param("warningTime") LocalDateTime warningTime);
    
    /**
     * 查询当前正在进行的订单
     * @return 当前订单列表
     */
    List<Order> selectCurrentOrders();
    
    /**
     * 根据日期范围查询订单
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单列表
     */
    List<Order> selectOrdersByDateRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 根据用户ID查询订单（包含座位信息）
     * @param userId 用户ID
     * @return 订单列表（包含座位信息）
     */
    List<Order> selectByUserIdWithSeat(@Param("userId") Long userId);

    /**
     * 使用乐观锁更新订单状态
     * @param id 订单ID
     * @param oldStatus 旧状态
     * @param newStatus 新状态
     * @param version 版本号
     * @return 影响行数，0表示更新失败（状态已改变或版本不匹配）
     */
    int updateStatusWithOptimisticLock(@Param("id") Long id, @Param("oldStatus") Integer oldStatus, @Param("newStatus") Integer newStatus, @Param("version") Integer version);

    /**
     * 使用乐观锁更新订单
     * @param order 订单对象
     * @return 影响行数，0表示版本不匹配
     */
    int updateWithVersion(Order order);

    /**
     * 根据ID查询订单（悲观锁）
     * @param id 订单ID
     * @return 订单对象
     */
    Order selectByIdForUpdate(@Param("id") Long id);

    /**
     * 查询已完成订单（用于统计）
     */
    List<Map<String, Object>> findCompletedOrdersBetween(
        @Param("startTime") LocalDateTime startTime, 
        @Param("endTime") LocalDateTime endTime
    );

    /**
     * 统计时间范围内的收入
     */
    Double sumRevenueBetween(
        @Param("startTime") LocalDateTime startTime, 
        @Param("endTime") LocalDateTime endTime
    );

    /**
     * 统计时间范围内已完成的订单数量
     */
    Long countCompletedOrdersBetween(
        @Param("startTime") LocalDateTime startTime, 
        @Param("endTime") LocalDateTime endTime
    );

    /**
     * 统计用户在时间范围内的订单数量
     */
    Long countByUserIdAndDateRange(
        @Param("userId") Long userId,
        @Param("startTime") LocalDateTime startTime, 
        @Param("endTime") LocalDateTime endTime
    );

    /**
     * 统计用户在时间范围内的消费金额
     */
    Double sumAmountByUserIdAndDateRange(
        @Param("userId") Long userId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );

    /**
     * 更新订单退款金额
     * @param id 订单ID
     * @param refundAmount 退款金额
     * @return 影响行数
     */
    int updateRefundAmount(@Param("id") Long id, @Param("refundAmount") java.math.BigDecimal refundAmount);
}
