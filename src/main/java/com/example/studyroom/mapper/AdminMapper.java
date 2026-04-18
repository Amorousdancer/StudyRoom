package com.example.studyroom.mapper;

import com.example.studyroom.entity.Admin;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理员Mapper接口
 */
@Mapper
public interface AdminMapper {

    /**
     * 插入管理员
     * @param admin 管理员对象
     * @return 影响行数
     */
    @Insert("INSERT INTO admin (username, password, real_name, phone, email, role, status, create_time, update_time) " +
            "VALUES (#{username}, #{password}, #{realName}, #{phone}, #{email}, #{role}, #{status}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Admin admin);

    /**
     * 根据ID查询管理员
     * @param id 管理员ID
     * @return 管理员对象
     */
    @Select("SELECT * FROM admin WHERE id = #{id}")
    Admin selectById(Long id);

    /**
     * 根据用户名查询管理员
     * @param username 用户名
     * @return 管理员对象
     */
    @Select("SELECT * FROM admin WHERE username = #{username}")
    Admin selectByUsername(String username);

    /**
     * 查询所有管理员
     * @return 管理员列表
     */
    @Select("SELECT * FROM admin ORDER BY create_time DESC")
    List<Admin> selectAll();

    /**
     * 分页查询管理员
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 管理员列表
     */
    @Select("SELECT * FROM admin ORDER BY create_time DESC LIMIT #{offset}, #{limit}")
    List<Admin> selectPage(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 查询管理员总数
     * @return 总数
     */
    @Select("SELECT COUNT(*) FROM admin")
    int countAll();

    /**
     * 更新管理员信息
     * @param admin 管理员对象
     * @return 影响行数
     */
    @Update("UPDATE admin SET username = #{username}, real_name = #{realName}, phone = #{phone}, " +
            "email = #{email}, role = #{role}, status = #{status}, update_time = #{updateTime} " +
            "WHERE id = #{id}")
    int update(Admin admin);

    /**
     * 更新管理员密码
     * @param id 管理员ID
     * @param password 新密码
     * @return 影响行数
     */
    @Update("UPDATE admin SET password = #{password}, update_time = #{updateTime} WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password, @Param("updateTime") LocalDateTime updateTime);

    /**
     * 更新管理员状态
     * @param id 管理员ID
     * @param status 状态
     * @return 影响行数
     */
    @Update("UPDATE admin SET status = #{status}, update_time = #{updateTime} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status, @Param("updateTime") LocalDateTime updateTime);

    /**
     * 更新最后登录时间
     * @param id 管理员ID
     * @return 影响行数
     */
    @Update("UPDATE admin SET last_login_time = #{lastLoginTime} WHERE id = #{id}")
    int updateLastLoginTime(@Param("id") Long id, @Param("lastLoginTime") LocalDateTime lastLoginTime);

    /**
     * 删除管理员
     * @param id 管理员ID
     * @return 影响行数
     */
    @Delete("DELETE FROM admin WHERE id = #{id}")
    int deleteById(Long id);

    /**
     * 检查用户名是否存在
     * @param username 用户名
     * @return 存在数量
     */
    @Select("SELECT COUNT(*) FROM admin WHERE username = #{username}")
    int checkUsernameExists(String username);

    /**
     * 检查手机号是否存在
     * @param phone 手机号
     * @return 存在数量
     */
    @Select("SELECT COUNT(*) FROM admin WHERE phone = #{phone}")
    int checkPhoneExists(String phone);

    /**
     * 检查邮箱是否存在
     * @param email 邮箱
     * @return 存在数量
     */
    @Select("SELECT COUNT(*) FROM admin WHERE email = #{email}")
    int checkEmailExists(String email);

    /**
     * 统计指定状态的管理员数量
     * @param status 状态
     * @return 管理员数量
     */
    @Select("SELECT COUNT(*) FROM admin WHERE status = #{status}")
    int countByStatus(@Param("status") Integer status);

    /**
     * 统计今日登录的管理员数量
     * @return 今日登录的管理员数量
     */
    @Select("SELECT COUNT(*) FROM admin WHERE DATE(last_login_time) = CURDATE()")
    int countTodayLogins();

    /**
     * 统计指定角色的管理员数量
     * @param role 角色
     * @return 管理员数量
     */
    @Select("SELECT COUNT(*) FROM admin WHERE role = #{role}")
    int countByRole(@Param("role") Integer role);

    /**
     * 获取管理员操作统计（最近7天）
     * @return 管理员ID列表
     */
    @Select("SELECT DISTINCT admin_id FROM operation_log WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)")
    List<Long> getActiveAdminIdsLast7Days();
}
