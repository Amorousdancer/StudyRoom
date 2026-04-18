package com.example.studyroom.mapper;

import com.example.studyroom.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper {
    
    /**
     * 插入用户
     * @param user 用户对象
     * @return 影响行数
     */
    int insert(User user);
    
    /**
     * 根据ID删除用户
     * @param id 用户ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 更新用户
     * @param user 用户对象
     * @return 影响行数
     */
    int update(User user);
    
    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户对象
     */
    User selectById(@Param("id") Long id);
    
    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户对象
     */
    User selectByUsername(@Param("username") String username);
    
    /**
     * 根据手机号查询用户
     * @param phone 手机号
     * @return 用户对象
     */
    User selectByPhone(@Param("phone") String phone);
    
    /**
     * 根据邮箱查询用户
     * @param email 邮箱
     * @return 用户对象
     */
    User selectByEmail(@Param("email") String email);
    
    /**
     * 查询所有用户
     * @return 用户列表
     */
    List<User> selectAll();
    
    /**
     * 根据状态查询用户
     * @param status 状态
     * @return 用户列表
     */
    List<User> selectByStatus(@Param("status") Integer status);
    
    /**
     * 分页查询用户
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 用户列表
     */
    List<User> selectByPage(@Param("offset") int offset, @Param("limit") int limit);
    
    /**
     * 统计用户总数
     * @return 总数
     */
    int countAll();
    
    /**
     * 更新用户余额
     * @param id 用户ID
     * @param amount 金额
     * @return 影响行数
     */
    int updateBalance(@Param("id") Long id, @Param("amount") java.math.BigDecimal amount);
    
    /**
     * 更新最后登录时间
     * @param id 用户ID
     * @return 影响行数
     */
    int updateLastLoginTime(@Param("id") Long id);
    
    /**
     * 检查用户名是否存在
     * @param username 用户名
     * @return 存在数量
     */
    int checkUsernameExists(@Param("username") String username);
    
    /**
     * 检查手机号是否存在
     * @param phone 手机号
     * @return 存在数量
     */
    int checkPhoneExists(@Param("phone") String phone);
    
    /**
     * 检查邮箱是否存在
     * @param email 邮箱
     * @return 存在数量
     */
    int checkEmailExists(@Param("email") String email);

    /**
     * 原子扣减余额（防止并发扣款）
     * @param id 用户ID
     * @param amount 扣减金额（正数）
     * @return 影响行数，0表示余额不足
     */
    int deductBalanceAtomic(@Param("id") Long id, @Param("amount") java.math.BigDecimal amount);

    /**
     * 原子增加余额
     * @param id 用户ID
     * @param amount 增加金额（正数）
     * @return 影响行数
     */
    int addBalanceAtomic(@Param("id") Long id, @Param("amount") java.math.BigDecimal amount);

    /**
     * 根据ID查询用户（悲观锁）
     * @param id 用户ID
     * @return 用户对象
     */
    User selectByIdForUpdate(@Param("id") Long id);
}
