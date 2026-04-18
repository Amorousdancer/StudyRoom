package com.example.studyroom.service;

import com.example.studyroom.entity.User;
import com.example.studyroom.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户服务类
 */
@Service
public class UserService {
    
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AlipayUserService alipayUserService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    /**
     * 用户注册
     * @param user 用户对象
     * @return 是否成功
     */
    public boolean register(User user) {
        // 验证必填字段
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new RuntimeException("用户名不能为空");
        }
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new RuntimeException("密码不能为空");
        }
        // 密码复杂度校验：至少8位，包含大写字母、小写字母和特殊字符
        validatePasswordComplexity(user.getPassword());
        
        // 检查用户名是否已存在
        if (userMapper.checkUsernameExists(user.getUsername()) > 0) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 校验手机号格式
        if (user.getPhone() != null && !user.getPhone().trim().isEmpty()) {
            if (!user.getPhone().matches("^1[3-9]\\d{9}$")) {
                throw new RuntimeException("手机号格式不正确");
            }
            if (userMapper.checkPhoneExists(user.getPhone()) > 0) {
                throw new RuntimeException("手机号已存在");
            }
        }

        // 校验邮箱格式
        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            if (!user.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                throw new RuntimeException("邮箱格式不正确");
            }
            if (userMapper.checkEmailExists(user.getEmail()) > 0) {
                throw new RuntimeException("邮箱已存在");
            }
        }
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // 设置默认值
        if (user.getBalance() == null) {
            user.setBalance(BigDecimal.ZERO);
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        
        boolean inserted = userMapper.insert(user) > 0;
        if (inserted) {
            alipayUserService.createForUser(user);
        }
        return inserted;
    }
    
    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 用户对象
     */
    public User login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if (user.getStatus() == 0) {
            throw new RuntimeException("账户已被禁用");
        }
        
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        // 更新最后登录时间
        userMapper.updateLastLoginTime(user.getId());
        user.setLastLoginTime(LocalDateTime.now());
        
        // 清除密码信息
        user.setPassword(null);
        
        return user;
    }
    
    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户对象
     */
    public User getUserByUsername(String username) {
        User user = userMapper.selectByUsername(username);
        if (user != null) {
            user.setPassword(null); // 清除密码信息
        }
        return user;
    }
    
    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户对象
     */
    public User getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user != null) {
            user.setPassword(null); // 清除密码信息
        }
        return user;
    }
    
    /**
     * 更新用户信息
     * @param user 用户对象
     * @return 是否成功
     */
    public boolean updateUser(User user) {
        if (user.getId() == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        
        User existingUser = userMapper.selectById(user.getId());
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 如果更新了用户名，检查新用户名是否已存在
        if (user.getUsername() != null && !user.getUsername().equals(existingUser.getUsername())) {
            if (userMapper.checkUsernameExists(user.getUsername()) > 0) {
                throw new RuntimeException("用户名已存在");
            }
        }
        
        // 如果更新了手机号，检查新手机号是否已存在
        if (user.getPhone() != null && !user.getPhone().equals(existingUser.getPhone())) {
            if (user.getPhone() != null && !user.getPhone().trim().isEmpty()) {
                if (userMapper.checkPhoneExists(user.getPhone()) > 0) {
                    throw new RuntimeException("手机号已存在");
                }
            }
        }
        
        // 如果更新了邮箱，检查新邮箱是否已存在
        if (user.getEmail() != null && !user.getEmail().equals(existingUser.getEmail())) {
            if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
                if (userMapper.checkEmailExists(user.getEmail()) > 0) {
                    throw new RuntimeException("邮箱已存在");
                }
            }
        }
        
        // 如果更新了密码，需要加密
        if (user.getPassword() != null && !user.getPassword().trim().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(null); // 不更新密码
        }
        
        return userMapper.update(user) > 0;
    }
    
    /**
     * 删除用户
     * @param id 用户ID
     * @return 是否成功
     */
    public boolean deleteUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        return userMapper.deleteById(id) > 0;
    }
    
    /**
     * 查询所有用户
     * @return 用户列表
     */
    public List<User> getAllUsers() {
        List<User> users = userMapper.selectAll();
        // 清除密码信息
        users.forEach(user -> user.setPassword(null));
        return users;
    }
    
    /**
     * 根据状态查询用户
     * @param status 状态
     * @return 用户列表
     */
    public List<User> getUsersByStatus(Integer status) {
        List<User> users = userMapper.selectByStatus(status);
        // 清除密码信息
        users.forEach(user -> user.setPassword(null));
        return users;
    }
    
    /**
     * 分页查询用户
     * @param page 页码（从1开始）
     * @param size 每页大小
     * @return 用户列表
     */
    public List<User> getUsersByPage(int page, int size) {
        int offset = (page - 1) * size;
        List<User> users = userMapper.selectByPage(offset, size);
        // 清除密码信息
        users.forEach(user -> user.setPassword(null));
        return users;
    }
    
    /**
     * 获取用户总数
     * @return 总数
     */
    public int getUserCount() {
        return userMapper.countAll();
    }
    
    /**
     * 更新用户余额
     * @param userId 用户ID
     * @param amount 金额（正数为充值，负数为扣费）
     * @return 是否成功
     */
    public boolean updateUserBalance(Long userId, BigDecimal amount) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 检查余额是否足够（扣费时）
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            BigDecimal newBalance = user.getBalance().add(amount);
            if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
                throw new RuntimeException("余额不足");
            }
        }
        
        return userMapper.updateBalance(userId, amount) > 0;
    }
    
    /**
     * 验证密码
     * @param userId 用户ID
     * @param password 密码
     * @return 是否匹配
     */
    public boolean validatePassword(Long userId, String password) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }
        return passwordEncoder.matches(password, user.getPassword());
    }
    
    /**
     * 修改密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 是否成功
     */
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        if (!validatePassword(userId, oldPassword)) {
            throw new RuntimeException("旧密码错误");
        }
        validatePasswordComplexity(newPassword);

        User user = new User();
        user.setId(userId);
        user.setPassword(passwordEncoder.encode(newPassword));

        return userMapper.update(user) > 0;
    }

    /**
     * 重置用户密码（管理员功能，无需旧密码）
     * @param userId 用户ID
     * @param newPassword 新密码
     * @return 是否成功
     */
    public boolean resetPassword(Long userId, String newPassword) {
        User existing = userMapper.selectById(userId);
        if (existing == null) {
            throw new RuntimeException("用户不存在");
        }

        User user = new User();
        user.setId(userId);
        user.setPassword(passwordEncoder.encode(newPassword));

        return userMapper.update(user) > 0;
    }

    /**
     * 校验密码复杂度：至少8位，包含大写字母、小写字母和特殊字符
     * @param password 明文密码
     */
    private void validatePasswordComplexity(String password) {
        if (password == null || password.length() < 8) {
            throw new RuntimeException("密码长度至少为8位");
        }
        if (!password.matches(".*[A-Z].*")) {
            throw new RuntimeException("密码必须包含至少一个大写字母");
        }
        if (!password.matches(".*[a-z].*")) {
            throw new RuntimeException("密码必须包含至少一个小写字母");
        }
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
            throw new RuntimeException("密码必须包含至少一个特殊字符（如 !@#$%^&* 等）");
        }
    }
}
