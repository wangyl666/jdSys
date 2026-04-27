package com.hotel.controller;

import com.hotel.common.Result;
import com.hotel.dto.LoginDTO;
import com.hotel.entity.User;
import com.hotel.service.AuthService;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO loginDTO) {
        return authService.login(loginDTO);
    }

    @GetMapping("/me")
    public Result<User> getCurrentUser() {
        return authService.getCurrentUser();
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success("退出登录成功", null);
    }
}
