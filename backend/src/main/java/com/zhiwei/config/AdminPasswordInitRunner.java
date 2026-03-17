package com.zhiwei.config;

import com.zhiwei.entity.User;
import com.zhiwei.mapper.UserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 启动时确保 admin 用户密码为 123456（BCrypt），便于登录。
 */
@Component
public class AdminPasswordInitRunner implements CommandLineRunner {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AdminPasswordInitRunner(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public void run(String... args) {
        User admin = userMapper.selectByUsername("admin");
        if (admin != null) {
            admin.setPassword(encoder.encode("123456"));
            userMapper.updateById(admin);
        }
    }
}
