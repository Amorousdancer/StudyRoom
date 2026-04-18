package com.example.studyroom.service;

import com.example.studyroom.entity.Admin;
import com.example.studyroom.mapper.AdminMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员服务类
 */
@Service
public class AdminService {

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private OperationLogService operationLogService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    /**
     * 管理员注册
     * @param admin 管理员对象
     * @return 是否成功
     */
    public boolean register(Admin admin, Long operatorId, jakarta.servlet.http.HttpServletRequest httpRequest) {
        // 验证必填字段
        if (admin.getUsername() == null || admin.getUsername().trim().isEmpty()) {
            throw new RuntimeException("用户名不能为空");
        }
        if (admin.getPassword() == null || admin.getPassword().trim().isEmpty()) {
            throw new RuntimeException("密码不能为空");
        }
        if (admin.getRealName() == null || admin.getRealName().trim().isEmpty()) {
            throw new RuntimeException("真实姓名不能为空");
        }
        
        // 检查用户名是否已存在
        if (adminMapper.checkUsernameExists(admin.getUsername()) > 0) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查手机号是否已存在
        if (admin.getPhone() != null && !admin.getPhone().trim().isEmpty()) {
            if (adminMapper.checkPhoneExists(admin.getPhone()) > 0) {
                throw new RuntimeException("手机号已存在");
            }
        }
        
        // 检查邮箱是否已存在
        if (admin.getEmail() != null && !admin.getEmail().trim().isEmpty()) {
            if (adminMapper.checkEmailExists(admin.getEmail()) > 0) {
                throw new RuntimeException("邮箱已存在");
            }
        }
        
        // 加密密码
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        
        // 设置默认值
        if (admin.getRole() == null) {
            admin.setRole(1); // 默认普通管理员
        }
        if (admin.getStatus() == null) {
            admin.setStatus(1); // 默认正常状态
        }
        
        LocalDateTime now = LocalDateTime.now();
        admin.setCreateTime(now);
        admin.setUpdateTime(now);

        int result = adminMapper.insert(admin);

        // 记录注册操作日志
        if (result > 0) {
            if (httpRequest != null) {
                operationLogService.log(operatorId, "管理员注册",
                    "注册新管理员: " + admin.getUsername() + " (" + admin.getRealName() + ")", httpRequest);
            } else {
                operationLogService.log(operatorId, "管理员注册",
                    "注册新管理员: " + admin.getUsername() + " (" + admin.getRealName() + ")");
            }
        }

        return result > 0;
    }
    
    /**
     * 管理员登录
     * @param username 用户名
     * @param password 密码
     * @return 管理员对象
     */
    public Admin login(String username, String password, HttpServletRequest httpRequest) {
        Admin admin = adminMapper.selectByUsername(username);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }
        
        if (admin.getStatus() == 0) {
            throw new RuntimeException("账户已被禁用");
        }
        
        if (!passwordEncoder.matches(password, admin.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        // 更新最后登录时间
        LocalDateTime now = LocalDateTime.now();
        adminMapper.updateLastLoginTime(admin.getId(), now);
        admin.setLastLoginTime(now);

        // 记录登录操作日志
        if (httpRequest != null) {
            operationLogService.log(admin.getId(), "管理员登录", "管理员登录系统", httpRequest);
        } else {
            operationLogService.log(admin.getId(), "管理员登录", "管理员登录系统");
        }

        // 清除密码信息
        admin.setPassword(null);

        return admin;
    }
    
    /**
     * 根据用户名查询管理员
     * @param username 用户名
     * @return 管理员对象
     */
    public Admin getAdminByUsername(String username) {
        Admin admin = adminMapper.selectByUsername(username);
        if (admin != null) {
            admin.setPassword(null); // 清除密码信息
        }
        return admin;
    }
    
    /**
     * 根据ID查询管理员
     * @param id 管理员ID
     * @return 管理员对象（不含密码）
     */
    public Admin getAdminById(Long id) {
        Admin admin = adminMapper.selectById(id);
        if (admin != null) {
            admin.setPassword(null); // 清除密码信息
        }
        return admin;
    }

    /**
     * 根据ID查询管理员（包含密码，仅用于内部权限校验）
     * @param id 管理员ID
     * @return 管理员对象
     */
    public Admin getAdminByIdInternal(Long id) {
        return adminMapper.selectById(id);
    }
    
    /**
     * 获取所有管理员
     * @return 管理员列表
     */
    public List<Admin> getAllAdmins() {
        List<Admin> admins = adminMapper.selectAll();
        // 清除所有管理员的密码信息
        admins.forEach(admin -> admin.setPassword(null));
        return admins;
    }
    
    /**
     * 分页获取管理员
     * @param page 页码
     * @param size 每页大小
     * @return 管理员列表
     */
    public List<Admin> getAdminsPage(int page, int size) {
        int offset = (page - 1) * size;
        List<Admin> admins = adminMapper.selectPage(offset, size);
        // 清除所有管理员的密码信息
        admins.forEach(admin -> admin.setPassword(null));
        return admins;
    }
    
    /**
     * 获取管理员总数
     * @return 总数
     */
    public int getAdminCount() {
        return adminMapper.countAll();
    }
    
    /**
     * 更新管理员信息
     * @param admin 管理员对象
     * @return 是否成功
     */
    public boolean updateAdmin(Admin admin) {
        // 检查管理员是否存在
        Admin existingAdmin = adminMapper.selectById(admin.getId());
        if (existingAdmin == null) {
            throw new RuntimeException("管理员不存在");
        }
        
        // 检查用户名是否被其他管理员使用
        if (admin.getUsername() != null && !admin.getUsername().equals(existingAdmin.getUsername())) {
            if (adminMapper.checkUsernameExists(admin.getUsername()) > 0) {
                throw new RuntimeException("用户名已存在");
            }
        }
        
        // 检查手机号是否被其他管理员使用
        if (admin.getPhone() != null && !admin.getPhone().equals(existingAdmin.getPhone())) {
            if (!admin.getPhone().trim().isEmpty() && adminMapper.checkPhoneExists(admin.getPhone()) > 0) {
                throw new RuntimeException("手机号已存在");
            }
        }

        // 检查邮箱是否被其他管理员使用
        if (admin.getEmail() != null && !admin.getEmail().equals(existingAdmin.getEmail())) {
            if (!admin.getEmail().trim().isEmpty() && adminMapper.checkEmailExists(admin.getEmail()) > 0) {
                throw new RuntimeException("邮箱已存在");
            }
        }
        
        admin.setUpdateTime(LocalDateTime.now());
        boolean result = adminMapper.update(admin) > 0;

        // 记录更新操作日志
        if (result) {
            operationLogService.log(admin.getId(), "更新管理员信息",
                "更新管理员信息: " + admin.getUsername());
        }

        return result;
    }
    
    /**
     * 更新管理员密码
     * @param id 管理员ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 是否成功
     */
    public boolean updatePassword(Long id, String oldPassword, String newPassword) {
        Admin admin = adminMapper.selectById(id);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }
        
        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, admin.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }
        
        // 加密新密码
        String encodedPassword = passwordEncoder.encode(newPassword);
        
        return adminMapper.updatePassword(id, encodedPassword, LocalDateTime.now()) > 0;
    }
    
    /**
     * 更新管理员状态
     * @param id 管理员ID
     * @param status 状态
     * @return 是否成功
     */
    public boolean updateStatus(Long id, Integer status) {
        Admin admin = adminMapper.selectById(id);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }
        
        return adminMapper.updateStatus(id, status, LocalDateTime.now()) > 0;
    }
    
    /**
     * 删除管理员
     * @param id 管理员ID
     * @param currentAdminId 当前管理员ID
     * @return 是否成功
     */
    public boolean deleteAdmin(Long id, Long currentAdminId) {
        Admin admin = adminMapper.selectById(id);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }
        
        // 检查当前管理员权限
        Admin currentAdmin = adminMapper.selectById(currentAdminId);
        if (currentAdmin == null || currentAdmin.getRole() != 2) {
            throw new RuntimeException("只有超级管理员才能删除管理员");
        }
        
        // 不能删除自己
        if (id.equals(currentAdminId)) {
            throw new RuntimeException("不能删除自己");
        }
        
        // 不能删除超级管理员
        if (admin.getRole() == 2) {
            throw new RuntimeException("不能删除超级管理员");
        }

        int result = adminMapper.deleteById(id);

        // 记录删除操作日志
        if (result > 0) {
            operationLogService.log(currentAdminId, "删除管理员",
                "删除管理员: " + admin.getUsername() + " (" + admin.getRealName() + ")");
        }

        return result > 0;
    }

    /**
     * 获取活跃管理员数量
     * @param status 状态
     * @return 活跃管理员数量
     */
    public int getActiveAdminCount() {
        return adminMapper.countByStatus(1);
    }

    /**
     * 获取今日登录管理员数量
     * @return 今日登录数量
     */
    public int getTodayLoginCount() {
        return adminMapper.countTodayLogins();
    }

    /**
     * 获取管理员角色分布
     * @return 角色分布统计
     */
    public Map<String, Integer> getRoleDistribution() {
        Map<String, Integer> distribution = new HashMap<>();
        distribution.put("superAdmin", adminMapper.countByRole(2));
        distribution.put("normalAdmin", adminMapper.countByRole(1));
        return distribution;
    }

    /**
     * 获取管理员统计信息
     * @return 统计信息
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalAdmins", getAdminCount());
        stats.put("activeAdmins", getActiveAdminCount());
        stats.put("todayLogins", getTodayLoginCount());
        stats.put("roleDistribution", getRoleDistribution());

        // 获取最近7天活跃管理员
        List<Long> activeAdminIds = adminMapper.getActiveAdminIdsLast7Days();
        stats.put("activeAdminsLast7Days", activeAdminIds.size());

        return stats;
    }

    /**
     * 重置管理员密码（超级管理员功能）
     * @param id 管理员ID
     * @param newPassword 新密码
     * @return 是否成功
     */
    public boolean resetPassword(Long id, String newPassword) {
        Admin admin = adminMapper.selectById(id);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }

        // 加密新密码
        String encodedPassword = passwordEncoder.encode(newPassword);
        int result = adminMapper.updatePassword(id, encodedPassword, LocalDateTime.now());

        // 记录密码重置操作日志
        if (result > 0) {
            operationLogService.log(id, "密码重置", "管理员密码被重置");
        }

        return result > 0;
    }
}
