package com.yongxing.tea.service;

import com.yongxing.tea.dto.LoginRequest;
import com.yongxing.tea.dto.LoginResponse;
import com.yongxing.tea.dto.RegisterRequest;
import com.yongxing.tea.entity.User;
import com.yongxing.tea.mapper.UserMapper;
import com.yongxing.tea.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public LoginResponse login(LoginRequest request) {
        User user = userMapper.findByUsername(request.getUsername());
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (user.getStatus() != 1) {
            throw new RuntimeException("用户已被禁用");
        }
        LoginResponse response = new LoginResponse();
        response.setToken(jwtUtil.generateToken(user.getUsername(), user.getRole()));
        response.setUsername(user.getUsername());
        response.setRealName(user.getRealName());
        response.setRole(user.getRole());
        return response;
    }

    public void register(RegisterRequest request) {
        if (userMapper.findByUsername(request.getUsername()) != null) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setRole("USER");
        userMapper.insert(user);
    }

    public User getByUsername(String username) {
        return userMapper.findByUsername(username);
    }
}
