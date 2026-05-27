package com.ly.backend.crowd.dto;

import lombok.Data; // 如果这行报红，请检查 IDEA 插件是否安装

@Data // 这个注解会自动生成 getUsername, setUsername 等方法
public class LoginDto {
    private String username;
    private String password;
    private String captcha;  // 前端填写的验证码
    private String uuid;     // 验证码的唯一标识(key)
}