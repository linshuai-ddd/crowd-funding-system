package com.ly.backend.crowd.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 关键映射：将网络请求 /uploads/** 映射到你本地的绝对路径
        // 注意：这里的 file: 后面必须用正斜杠 /
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:C:/Users/29321/Desktop/crowd_upload/");
    }
}