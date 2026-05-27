package com.ly.backend.crowd.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 全局配置
 * 包含：跨域设置 (CORS) 和 静态资源映射 (图片访问)
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 1. 配置跨域请求
     * 允许前端 (localhost:8080) 访问后端接口
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * 2. 配置静态资源映射
     * 作用：让浏览器通过 http://localhost:9090/images/xxx.jpg 访问到本地硬盘的文件
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 本地磁盘路径 (请确保这个文件夹真实存在，且里面有图片)
        // 格式要求：必须以 file: 开头，以 / 结尾
        String localPath = "file:C:/Users/29321/Desktop/crowd_upload/";

        // 映射规则：当访问 /images/** 时，去 localPath 找文件
        registry.addResourceHandler("/images/**")
                .addResourceLocations(localPath);
    }
}