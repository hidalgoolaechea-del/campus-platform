package com.campus.service;

import com.campus.entity.User;
import com.campus.mapper.UserMapper;
import com.campus.utils.JwtUtil;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public Result<?> register(User user) {
        if (user.getPhone() == null || user.getPhone().trim().isEmpty()) {
            return Result.error("手机号不能为空");
        }
        String phone = user.getPhone().trim();
        if (!phone.matches("^1[3-9]\\d{9}$")) {
            return Result.error("请输入正确的手机号");
        }
        User existPhoneUser = userMapper.findByPhone(phone);
        if (existPhoneUser != null) {
            return Result.error("该手机号已被注册，请直接登录");
        }
        User existUser = userMapper.findByUsername(phone);
        if (existUser != null) {
            return Result.error("账号已存在");
        }
        user.setUsername(phone);
        user.setPhone(phone);
        user.setRole("user");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userMapper.insert(user);
        return Result.success("注册成功");
    }

    public Result<?> login(String phone, String password) {
        if (phone == null || phone.trim().isEmpty()) {
            return Result.error("请输入手机号");
        }
        String normalizedPhone = phone.trim();
        if (!normalizedPhone.matches("^1[3-9]\\d{9}$")) {
            return Result.error("请输入正确的手机号");
        }
        User user = userMapper.findByPhone(normalizedPhone);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (!verifyPassword(password, user.getPassword())) {
            return Result.error("密码错误");
        }
        if (user.getStatus() != 1) {
            return Result.error("账号已被禁用");
        }
        upgradePasswordIfNeeded(user, password);
        syncUsernameWithPhone(user);
        user.setPassword(null);
        return Result.success(user);
    }

    public Result<?> updateUserInfo(User user) {
        User existUser = userMapper.findById(user.getId());
        if (existUser == null) {
            return Result.error("用户不存在");
        }
        if (user.getNickname() != null) {
            existUser.setNickname(user.getNickname());
        }
        if (user.getEmail() != null) {
            existUser.setEmail(user.getEmail());
        }
        if (user.getPhone() != null && !user.getPhone().equals(existUser.getPhone())) {
            return Result.error("手机号作为唯一身份ID，注册后不可修改");
        }
        if (user.getAvatar() != null) {
            existUser.setAvatar(user.getAvatar());
        }
        syncUsernameWithPhone(existUser);
        userMapper.update(existUser);
        User latest = userMapper.findById(existUser.getId());
        if (latest != null) {
            latest.setPassword(null);
            return Result.success("更新成功", latest);
        }
        return Result.success("更新成功");
    }

    public Result<?> updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (!verifyPassword(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }
        userMapper.updatePassword(userId, passwordEncoder.encode(newPassword));
        return Result.success("密码修改成功");
    }

    public Result<?> checkUsername(String username) {
        User user = userMapper.findByUsername(username);
        if (user != null) {
            return Result.error("用户名已存在");
        }
        return Result.success("用户名可用");
    }

    public Result<?> getUserInfo(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        syncUsernameWithPhone(user);
        user.setPassword(null);
        return Result.success(user);
    }

    private boolean verifyPassword(String rawPassword, String storedPassword) {
        if (storedPassword != null && storedPassword.startsWith("$2")) {
            return passwordEncoder.matches(rawPassword, storedPassword);
        }
        return rawPassword.equals(storedPassword);
    }

    private void upgradePasswordIfNeeded(User user, String rawPassword) {
        if (user.getPassword() == null || !user.getPassword().startsWith("$2")) {
            userMapper.updatePassword(user.getId(), passwordEncoder.encode(rawPassword));
        }
    }

    private void syncUsernameWithPhone(User user) {
        if (user == null || user.getId() == null) {
            return;
        }
        if (user.getPhone() == null || user.getPhone().trim().isEmpty()) {
            return;
        }
        String phone = user.getPhone().trim();
        if (!phone.equals(user.getUsername())) {
            userMapper.updateUsernameById(user.getId(), phone);
            user.setUsername(phone);
        }
    }
}
