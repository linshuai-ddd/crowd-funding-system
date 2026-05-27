package com.ly.backend.crowd.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ly.backend.crowd.common.Result;
import com.ly.backend.crowd.entity.SysBanner;
import com.ly.backend.crowd.service.ISysBannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/banner")
public class SysBannerController {

    @Autowired
    private ISysBannerService bannerService;

    // ================= 前台接口 =================

    /**
     * 获取首页激活状态的轮播图
     */
    @GetMapping("/list")
    public Result<List<SysBanner>> getActiveBanners() {
        QueryWrapper<SysBanner> qw = new QueryWrapper<>();
        qw.eq("status", 1);        // 只查询状态为 1 (显示) 的图片
        qw.orderByAsc("sort");     // 按照排序号从小到大排列

        List<SysBanner> list = bannerService.list(qw);
        return Result.success(list);
    }

    // ================= 后台管理接口 =================

    /**
     * 管理员：获取所有轮播图（包含隐藏的）
     */
    @GetMapping("/admin/list")
    public Result<List<SysBanner>> getAllBanners() {
        QueryWrapper<SysBanner> qw = new QueryWrapper<>();
        qw.orderByAsc("sort"); // 按权重排序
        return Result.success(bannerService.list(qw));
    }

    /**
     * 管理员：新增轮播图
     */
    @PostMapping("/add")
    public Result<String> addBanner(@RequestBody SysBanner banner) {
        if (banner.getStatus() == null) {
            banner.setStatus(1); // 默认显示
        }
        bannerService.save(banner);
        return Result.success("新增成功");
    }

    /**
     * 管理员：更新轮播图信息或状态
     */
    @PostMapping("/update")
    public Result<String> updateBanner(@RequestBody SysBanner banner) {
        bannerService.updateById(banner);
        return Result.success("更新成功");
    }

    /**
     * 管理员：删除轮播图
     */
    @PostMapping("/delete")
    public Result<String> deleteBanner(@RequestParam Long id) {
        bannerService.removeById(id);
        return Result.success("删除成功");
    }
}