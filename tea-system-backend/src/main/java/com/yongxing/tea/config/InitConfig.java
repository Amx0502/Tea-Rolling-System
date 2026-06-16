package com.yongxing.tea.config;

import com.yongxing.tea.entity.User;
import com.yongxing.tea.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InitConfig implements CommandLineRunner {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) {
        if (userMapper.findByUsername("admin") == null) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin"));
            admin.setRealName("管理员");
            admin.setRole("ADMIN");
            userMapper.insert(admin);
            System.out.println("=== 初始化管理员账号: admin / admin ===");
        }
        if (userMapper.findByUsername("user1") == null) {
            User user = new User();
            user.setUsername("user1");
            user.setPassword(passwordEncoder.encode("user1"));
            user.setRealName("操作员1");
            user.setRole("USER");
            userMapper.insert(user);
            System.out.println("=== 初始化操作员账号: user1 / user1 ===");
        }
    }
}
