package com.example.studyroom.mapper;

import com.example.studyroom.entity.OperationLog;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志Mapper接口
 */
@Mapper
public interface OperationLogMapper {

    /**
     * 插入操作日志
     * @param log 操作日志对象
     * @return 影响行数
     */
    @Insert("INSERT INTO operation_log (admin_id, operation, description, ip_address, user_agent, create_time) " +
            "VALUES (#{adminId}, #{operation}, #{description}, #{ipAddress}, #{userAgent}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OperationLog log);

    /**
     * 根据管理员ID查询操作日志
     * @param adminId 管理员ID
     * @param limit 限制数量
     * @return 操作日志列表
     */
    @Select("SELECT * FROM operation_log WHERE admin_id = #{adminId} ORDER BY create_time DESC LIMIT #{limit}")
    List<OperationLog> selectByAdminId(@Param("adminId") Long adminId, @Param("limit") int limit);

    /**
     * 分页查询操作日志
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 操作日志列表
     */
    @Select("SELECT * FROM operation_log ORDER BY create_time DESC LIMIT #{offset}, #{limit}")
    List<OperationLog> selectPage(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 查询操作日志总数
     * @return 总数
     */
    @Select("SELECT COUNT(*) FROM operation_log")
    int countAll();

    /**
     * 根据时间范围查询操作日志
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 操作日志列表
     */
    @Select("SELECT * FROM operation_log WHERE create_time >= #{startTime} AND create_time <= #{endTime} ORDER BY create_time DESC")
    List<OperationLog> selectByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 根据操作类型查询日志
     * @param operation 操作类型
     * @return 操作日志列表
     */
    @Select("SELECT * FROM operation_log WHERE operation = #{operation} ORDER BY create_time DESC LIMIT 100")
    List<OperationLog> selectByOperation(@Param("operation") String operation);

    /**
     * 统计今日操作次数
     * @return 今日操作次数
     */
    @Select("SELECT COUNT(*) FROM operation_log WHERE DATE(create_time) = CURDATE()")
    int countTodayOperations();

    /**
     * 统计管理员今日操作次数
     * @param adminId 管理员ID
     * @return 今日操作次数
     */
    @Select("SELECT COUNT(*) FROM operation_log WHERE admin_id = #{adminId} AND DATE(create_time) = CURDATE()")
    int countAdminTodayOperations(@Param("adminId") Long adminId);

    /**
     * 获取最近7天活跃管理员统计
     * @return 活跃管理员数量
     */
    @Select("SELECT COUNT(DISTINCT admin_id) FROM operation_log WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)")
    int countActiveAdminsLast7Days();
}