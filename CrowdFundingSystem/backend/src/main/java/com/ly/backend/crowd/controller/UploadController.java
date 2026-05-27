package com.ly.backend.crowd.controller;

import com.ly.backend.crowd.common.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
public class UploadController {

    // 你的本地图片存放绝对路径（注意末尾要有 \\）
    private static final String UPLOAD_DIR = "C:\\Users\\29321\\Desktop\\crowd_upload\\";

    @PostMapping
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("上传失败，请选择文件");
        }

        try {
            // 1. 判断目录是否存在，不存在则自动创建
            File dir = new File(UPLOAD_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 2. 提取原始文件名和后缀 (如 .jpg, .png)
            String originalFilename = file.getOriginalFilename();
            String ext = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                ext = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // 3. 生成全球唯一的 UUID 作为新文件名，防止多张同名图片互相覆盖
            String newFilename = UUID.randomUUID().toString() + ext;

            // 4. 将文件保存到你的 C 盘目录
            File dest = new File(UPLOAD_DIR + newFilename);
            file.transferTo(dest);

            // 5. 返回一个虚拟路径给前端存入数据库（比如 /uploads/xxxx.jpg）
            return Result.success("/uploads/" + newFilename);

        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }
}