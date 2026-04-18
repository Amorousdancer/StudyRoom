package com.example.studyroom.service;

import com.example.studyroom.entity.AlipayUser;
import com.example.studyroom.entity.User;
import com.example.studyroom.mapper.AlipayUserMapper;
import com.example.studyroom.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AlipayUserService {

    @Autowired
    private AlipayUserMapper alipayUserMapper;

    @Autowired
    private UserMapper userMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 用户注册时自动创建对应的支付宝账户
     * account = 用户手机号, 支付密码 = 123456, 初始余额 = 1000
     */
    public void createForUser(User user) {
        if (user.getPhone() == null || user.getPhone().trim().isEmpty()) {
            return;
        }
        AlipayUser alipayUser = new AlipayUser();
        alipayUser.setAccount(user.getPhone());
        alipayUser.setPaymentPassword(passwordEncoder.encode("123456"));
        alipayUser.setBalance(new BigDecimal("1000.00"));
        alipayUser.setNickname(user.getNickname());
        alipayUser.setStatus(1);
        alipayUserMapper.insert(alipayUser);
    }

    /**
     * 模拟支付宝支付：通过账号查询支付宝账户，扣款并给用户加余额
     */
    @Transactional
    public boolean pay(String account, String paymentPassword, Long userId, BigDecimal amount) {
        // 1. 查询支付宝账户
        AlipayUser alipayUser = alipayUserMapper.selectByAccount(account);
        if (alipayUser == null) {
            throw new RuntimeException("支付宝账号不存在");
        }
        if (alipayUser.getStatus() == 0) {
            throw new RuntimeException("支付宝账号已被禁用");
        }

        // 2. 验证支付密码
        if (!passwordEncoder.matches(paymentPassword, alipayUser.getPaymentPassword())) {
            throw new RuntimeException("支付密码错误");
        }

        // 3. 检查余额
        if (alipayUser.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("支付宝余额不足，当前余额：¥" + alipayUser.getBalance());
        }

        // 4. 原子扣减支付宝余额
        int rows = alipayUserMapper.deductBalanceAtomic(alipayUser.getId(), amount);
        if (rows == 0) {
            throw new RuntimeException("扣款失败，请重试");
        }

        // 5. 给用户加余额
        rows = userMapper.updateBalance(userId, amount);
        if (rows == 0) {
            throw new RuntimeException("充值失败，请重试");
        }

        return true;
    }

    /**
     * 查询支付宝账户信息（不返回密码）
     */
    public AlipayUser getAccountInfo(String account) {
        AlipayUser alipayUser = alipayUserMapper.selectByAccount(account);
        if (alipayUser != null) {
            alipayUser.setPaymentPassword(null);
        }
        return alipayUser;
    }
}
