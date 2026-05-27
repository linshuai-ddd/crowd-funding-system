package com.ly.backend.crowd.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.ly.backend.crowd.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/common")
public class CommonController {

    // 读取配置文件中的文件存储路径，如果没有配置则默认用 D:/files/
    @Value("${file.upload.path:D:/files/}")
    private String uploadPath;

    @PostMapping("/upload")
    public Result<String> upload(MultipartFile file) throws IOException {
        if (file == null) {
            return Result.error("请选择文件");
        }

        // 1. 生成唯一文件名 (uuid + 后缀)
        String originalFilename = file.getOriginalFilename();
        String suffix = FileUtil.getSuffix(originalFilename);
        String fileName = IdUtil.simpleUUID() + "." + suffix;

        // 2. 确保目录存在
        if (!FileUtil.exist(uploadPath)) {
            FileUtil.mkdir(uploadPath);
        }

        // 3. 保存文件到本地磁盘
        file.transferTo(new File(uploadPath + fileName));

        // 4. 返回可访问的 URL 路径 (假设你有配置静态资源映射 /images/** -> 本地目录)
        // 这里简单返回 /images/文件名，需要在 WebMvcConfig 里配置映射
        return Result.success("/images/" + fileName);
    }
}