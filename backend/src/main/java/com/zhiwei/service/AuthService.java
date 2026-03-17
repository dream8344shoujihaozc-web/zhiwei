package com.zhiwei.service;

import com.zhiwei.entity.Role;
import com.zhiwei.entity.User;
import com.zhiwei.mapper.RoleMapper;
import com.zhiwei.mapper.UserMapper;
import com.zhiwei.util.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UserMapper userMapper, RoleMapper roleMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.jwtUtil = jwtUtil;
    }

    public Map<String, Object> login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user == null || !encoder.matches(password, user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("账号已禁用");
        }
        List<Role> roles = roleMapper.selectByUserId(user.getId());
        String roleCode = roles.isEmpty() ? "buyer" : roles.get(0).getCode();
        String token = jwtUtil.createToken(user.getId(), user.getUsername(), roleCode);
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("role", roleCode);
        return data;
    }

    public Map<String, Object> register(String username, String password, String nickname, String roleCode) {
        if (userMapper.selectByUsername(username) != null) {
            throw new RuntimeException("用户名已存在");
        }
        if (roleCode == null || roleCode.isEmpty()) roleCode = "buyer";
        Role role = roleMapper.selectByCode(roleCode);
        if (role == null) role = roleMapper.selectByCode("buyer");

        User user = new User();
        user.setUsername(username);
        user.setPassword(encoder.encode(password));
        user.setNickname(nickname != null ? nickname : username);
        user.setStatus(1);
        userMapper.insert(user);
        roleMapper.insertUserRole(user.getId(), role.getId());

        String token = jwtUtil.createToken(user.getId(), user.getUsername(), roleCode);
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("role", roleCode);
        return data;
    }
}
