package com.sweettest2.airesumeplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sweettest2.airesumeplatform.common.exception.BusinessException;
import com.sweettest2.airesumeplatform.common.result.ResultCode;
import com.sweettest2.airesumeplatform.common.util.JwtUtil;
import com.sweettest2.airesumeplatform.entity.User;
import com.sweettest2.airesumeplatform.mapper.UserMapper;
import com.sweettest2.airesumeplatform.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigInteger;
import java.security.MessageDigest;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    @Transactional
    public User register(String username, String password, String email) {
        User exist = getByUsername(username);
        if (exist != null) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        save(user);
        user.setPassword(null);
        return user;
    }

    @Override
    @Transactional
    public String login(String username, String password) {
        User user = getByUsername(username);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        if (verifyPassword(password, user)) {
            return jwtUtil.generateToken(user.getId(), user.getUsername());
        }
        throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
    }

    @Override
    public User getByUsername(String username) {
        return getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
    }

    /**
     * 密码校验，兼容旧MD5格式并自动升级为BCrypt
     */
    private boolean verifyPassword(String rawPassword, User user) {
        String stored = user.getPassword();

        // BCrypt格式直接校验
        if (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$")) {
            return passwordEncoder.matches(rawPassword, stored);
        }

        // 旧MD5格式：校验后自动升级
        if (stored.equals(md5(rawPassword))) {
            log.info("检测到MD5密码，自动升级为BCrypt, userId={}", user.getId());
            user.setPassword(passwordEncoder.encode(rawPassword));
            updateById(user);
            return true;
        }

        return false;
    }

    /**
     * 仅用于兼容旧数据的MD5计算，新密码统一使用BCrypt
     */
    private String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes());
            return new BigInteger(1, digest).toString(16);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
