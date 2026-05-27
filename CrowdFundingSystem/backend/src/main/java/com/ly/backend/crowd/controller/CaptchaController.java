package com.ly.backend.crowd.controller;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import com.ly.backend.crowd.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/common")
public class CaptchaController {

    // 简单的内存存储 (生产环境建议用 Redis)
    public static final Map<String, String> CAPTCHA_STORE = new ConcurrentHashMap<>();

    @GetMapping("/captcha")
    public void getCaptcha(String key, HttpServletResponse response) throws IOException {
        // 定义图形验证码的长、宽、位数、干扰线条数
        LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(120, 40, 4, 20);

        // 将验证码存入 Map，用于后续登录校验
        CAPTCHA_STORE.put(key, lineCaptcha.getCode());

        // 输出图片流到前端
        response.setContentType("image/jpeg");
        lineCaptcha.write(response.getOutputStream());
    }
}