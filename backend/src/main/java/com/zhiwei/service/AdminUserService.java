package com.zhiwei.service;

import com.zhiwei.entity.Role;
import com.zhiwei.entity.User;
import com.zhiwei.mapper.RoleMapper;
import com.zhiwei.mapper.UserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminUserService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AdminUserService(UserMapper userMapper, RoleMapper roleMapper) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
    }

    @Transactional
    public User save(User user, String roleCode) {
        if (user.getId() == null) {
            if (userMapper.selectByUsername(user.getUsername()) != null) {
                throw new RuntimeException("用户名已存在");
            }
            user.setPassword(encoder.encode(user.getPassword() != null ? user.getPassword() : "123456"));
            if (user.getStatus() == null) user.setStatus(1);
            userMapper.insert(user);
            Role role = roleMapper.selectByCode(roleCode != null && !roleCode.isEmpty() ? roleCode : "buyer");
            if (role != null) roleMapper.insertUserRole(user.getId(), role.getId());
            return user;
        }
        User exist = userMapper.selectById(user.getId());
        if (exist == null) throw new RuntimeException("用户不存在");
        if (user.getNickname() != null) exist.setNickname(user.getNickname());
        if (user.getPhone() != null) exist.setPhone(user.getPhone());
        if (user.getEmail() != null) exist.setEmail(user.getEmail());
        if (user.getStatus() != null) exist.setStatus(user.getStatus());
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            exist.setPassword(encoder.encode(user.getPassword()));
        }
        userMapper.updateById(exist);
        if (roleCode != null && !roleCode.isEmpty()) {
            roleMapper.deleteUserRoleByUserId(user.getId());
            Role role = roleMapper.selectByCode(roleCode);
            if (role != null) roleMapper.insertUserRole(user.getId(), role.getId());
        }
        return userMapper.selectById(user.getId());
    }

    @Transactional
    public void delete(Long id) {
        User u = userMapper.selectById(id);
        if (u == null) throw new RuntimeException("用户不存在");
        if ("admin".equals(u.getUsername())) throw new RuntimeException("不能删除管理员账号");
        roleMapper.deleteUserRoleByUserId(id);
        userMapper.deleteById(id);
    }
}
