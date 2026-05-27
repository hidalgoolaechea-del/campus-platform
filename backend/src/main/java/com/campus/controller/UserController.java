package com.campus.controller;

import com.campus.entity.User;
import com.campus.service.UserService;
import com.campus.utils.JwtUtil;
import com.campus.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public Result<?> register(@RequestBody User user) {
        return userService.register(user);
    }

    @PostMapping("/login")
    public Result<?> login(@RequestBody User user) {
        Result<?> result = userService.login(user.getPhone(), user.getPassword());
        if (result.getCode() == 200) {
            Map<String, Object> data = new HashMap<>();
            User userInfo = (User) result.getData();
            String token = jwtUtil.generateToken(userInfo.getId(), userInfo.getUsername(), userInfo.getRole());
            data.put("token", token);
            data.put("user", userInfo);
            return Result.success(data);
        }
        return result;
    }

    @GetMapping("/info")
    public Result<?> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        return userService.getUserInfo(userId);
    }

    @PutMapping("/info")
    public Result<?> updateUserInfo(@RequestBody User user, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        user.setId(userId);
        return userService.updateUserInfo(user);
    }

    @PutMapping("/password")
    public Result<?> updatePassword(@RequestBody Map<String, String> passwordData, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        return userService.updatePassword(userId, passwordData.get("oldPassword"), passwordData.get("newPassword"));
    }

    @GetMapping("/check-username")
    public Result<?> checkUsername(@RequestParam String username) {
        return userService.checkUsername(username);
    }

    /** 查看其他用户公开资料（头像、昵称等，不含密码），需登录 */
    @GetMapping("/profile/{id}")
    public Result<?> getUserProfile(@PathVariable("id") Long id) {
        return userService.getUserInfo(id);
    }
}
