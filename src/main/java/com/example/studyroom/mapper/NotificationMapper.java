package com.example.studyroom.mapper;

import com.example.studyroom.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知Mapper接口
 */
@Mapper
public interface NotificationMapper {
    
    /**
     * 插入通知
     * @param notification 通知对象
     * @return 影响行数
     */
    int insert(Notification notification);
    
    /**
     * 根据ID删除通知
     * @param id 通知ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 更新通知
     * @param notification 通知对象
     * @return 影响行数
     */
    int update(Notification notification);
    
    /**
     * 根据ID查询通知
     * @param id 通知ID
     * @return 通知对象
     */
    Notification selectById(@Param("id") Long id);
    
    /**
     * 根据用户ID查询通知
     * @param userId 用户ID
     * @return 通知列表
     */
    List<Notification> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户ID和类型查询通知
     * @param userId 用户ID
     * @param type 通知类型
     * @return 通知列表
     */
    List<Notification> selectByUserIdAndType(@Param("userId") Long userId, @Param("type") Integer type);
    
    /**
     * 根据用户ID查询未读通知
     * @param userId 用户ID
     * @return 通知列表
     */
    List<Notification> selectUnreadByUserId(@Param("userId") Long userId);
    
    /**
     * 统计用户未读通知数量
     * @param userId 用户ID
     * @return 未读通知数量
     */
    int countUnreadByUserId(@Param("userId") Long userId);
    
    /**
     * 标记用户所有通知为已读
     * @param userId 用户ID
     * @return 影响行数
     */
    int markAllAsReadByUserId(@Param("userId") Long userId);
    
    /**
     * 删除过期通知
     * @param expiredTime 过期时间
     * @return 影响行数
     */
    int deleteExpiredNotifications(@Param("expiredTime") LocalDateTime expiredTime);
    
    /**
     * 分页查询用户通知
     * @param userId 用户ID
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 通知列表
     */
    List<Notification> selectByUserIdAndPage(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);
    
    /**
     * 查询所有通知
     * @return 通知列表
     */
    List<Notification> selectAll();
}
