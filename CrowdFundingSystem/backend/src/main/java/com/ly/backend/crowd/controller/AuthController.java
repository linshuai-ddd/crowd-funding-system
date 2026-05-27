package com.ly.backend.crowd.controller;

import com.ly.backend.crowd.common.Result;
import com.ly.backend.crowd.entity.SysUser;
import com.ly.backend.crowd.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth") // 接口前缀，比如 /api/auth/login
public class AuthController {

    @Autowired
    private IUserService userService;

    // 登录接口
    @PostMapping("/login")
    public Result<SysUser> login(@RequestBody SysUser form) {
        try {
            SysUser user = userService.login(form.getUsername(), form.getPassword());
            return Result.success(user, "登录成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 注册接口
    @PostMapping("/register")
    public Result<Object> register(@RequestBody SysUser form) {
        try {
            userService.register(form);
            return Result.success(null, "注册成功，请登录");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}