package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.User;
import com.zhiwei.mapper.UserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserProfileController {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserProfileController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    private Long userId(HttpServletRequest req) {
        return (Long) req.getAttribute("userId");
    }

    @GetMapping("/profile")
    public Result<User> profile(HttpServletRequest req) {
        User u = userMapper.selectById(userId(req));
        if (u == null) return Result.fail("用户不存在");
        u.setPassword(null);
        return Result.ok(u);
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody Map<String, String> body, HttpServletRequest req) {
        User u = userMapper.selectById(userId(req));
        if (u == null) return Result.fail("用户不存在");
        if (body.containsKey("nickname")) u.setNickname(body.get("nickname"));
        if (body.containsKey("phone")) u.setPhone(body.get("phone"));
        if (body.containsKey("email")) u.setEmail(body.get("email"));
        userMapper.updateById(u);
        return Result.ok(null);
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody Map<String, String> body, HttpServletRequest req) {
        String oldPwd = body.get("oldPassword");
        String newPwd = body.get("newPassword");
        if (newPwd == null || newPwd.length() < 6) return Result.fail("新密码至少6位");
        User u = userMapper.selectById(userId(req));
        if (u == null || !encoder.matches(oldPwd, u.getPassword())) return Result.fail("原密码错误");
        u.setPassword(encoder.encode(newPwd));
        userMapper.updateById(u);
        return Result.ok(null);
    }
}
