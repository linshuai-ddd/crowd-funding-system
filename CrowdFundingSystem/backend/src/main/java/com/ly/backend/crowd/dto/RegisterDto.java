package com.ly.backend.crowd.dto;

import lombok.Data;

/**
 * 注册请求参数封装类
 * 前端传参: { "username": "...", "password": "...", "email": "..." }
 */
@Data
public class RegisterDto {
    private String username;
    private String password;
    private String email;
    private String phone;
}