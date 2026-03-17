package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.Role;
import com.zhiwei.entity.User;
import com.zhiwei.mapper.RoleMapper;
import com.zhiwei.mapper.UserMapper;
import com.zhiwei.service.AdminUserService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/user")
public class AdminUserController {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final AdminUserService adminUserService;

    public AdminUserController(UserMapper userMapper, RoleMapper roleMapper, AdminUserService adminUserService) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.adminUserService = adminUserService;
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> list(HttpServletRequest req,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        int offset = (page - 1) * size;
        List<User> list = userMapper.selectList(keyword, status, offset, size);
        for (User u : list) {
            List<Role> roles = roleMapper.selectByUserId(u.getId());
            if (roles != null && !roles.isEmpty()) u.setRole(roles.get(0).getCode());
        }
        long total = userMapper.countList(keyword, status);
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return Result.ok(result);
    }

    @PostMapping("/save")
    public Result<User> save(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        User user = new User();
        if (body.get("id") != null) user.setId(((Number) body.get("id")).longValue());
        user.setUsername((String) body.get("username"));
        user.setPassword((String) body.get("password"));
        user.setNickname((String) body.get("nickname"));
        user.setPhone((String) body.get("phone"));
        user.setEmail((String) body.get("email"));
        user.setStatus(body.get("status") != null ? ((Number) body.get("status")).intValue() : null);
        String role = (String) body.get("role");
        return Result.ok(adminUserService.save(user, role));
    }

    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody Map<String, Long> body, HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        adminUserService.delete(body.get("id"));
        return Result.ok(null);
    }
}
