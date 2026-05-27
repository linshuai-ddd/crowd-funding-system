package com.ly.backend.crowd.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

import com.ly.backend.crowd.common.Result;
import com.ly.backend.crowd.service.IUserService;
import com.ly.backend.crowd.service.IProjectService;
import com.ly.backend.crowd.service.ISysOrderService;

// 【新增】引入我们刚刚写好 SQL 的两个 Mapper
import com.ly.backend.crowd.mapper.ProjectInfoMapper;
import com.ly.backend.crowd.mapper.SysOrderMapper;

@RestController
@RequestMapping("/admin/dashboard")
public class DashboardController {

    @Autowired
    private IUserService userService;

    @Autowired
    private IProjectService projectService;

    @Autowired
    private ISysOrderService sysOrderService;

    // 【新增】注入 Mapper
    @Autowired
    private ProjectInfoMapper projectInfoMapper;

    @Autowired
    private SysOrderMapper sysOrderMapper;

    @GetMapping("/statistics")
    public Result getStatistics() {
        Map<String, Object> data = new HashMap<>();

        // 1. 顶部数据卡片：实时查总数
        data.put("totalUsers", userService.count());
        data.put("totalProjects", projectService.count());
        data.put("totalOrders", sysOrderService.count());

        // 2. 准备图表的 X轴（最近6个月，例如 "2026-04"）和 Y轴（默认全为 0）
        String[] months = new String[6];
        int[] projectTrend = new int[6];
        int[] orderTrend = new int[6];

        YearMonth currentMonth = YearMonth.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        for (int i = 5; i >= 0; i--) {
            // 倒推生成最近 6 个月的月份字符串
            months[i] = currentMonth.minusMonths(5 - i).format(formatter);
            projectTrend[i] = 0;
            orderTrend[i] = 0;
        }

        // 3. 查询真实的【项目】发布数据并填入对应的月份
        List<Map<String, Object>> projectStats = projectInfoMapper.getProjectCountByMonth();
        if (projectStats != null) {
            for (Map<String, Object> stat : projectStats) {
                String monthStr = String.valueOf(stat.get("month")); // 数据库查出的格式是 "YYYY-MM"
                int count = Integer.parseInt(String.valueOf(stat.get("count")));

                // 遍历我们生成的 X 轴，如果月份对得上，就把数量填进去
                for (int i = 0; i < 6; i++) {
                    if (months[i].equals(monthStr)) {
                        projectTrend[i] = count;
                        break;
                    }
                }
            }
        }

        // 4. 查询真实的【订单】履约数据并填入对应的月份
        List<Map<String, Object>> orderStats = sysOrderMapper.getOrderCountByMonth();
        if (orderStats != null) {
            for (Map<String, Object> stat : orderStats) {
                String monthStr = String.valueOf(stat.get("month"));
                int count = Integer.parseInt(String.valueOf(stat.get("count")));

                for (int i = 0; i < 6; i++) {
                    if (months[i].equals(monthStr)) {
                        orderTrend[i] = count;
                        break;
                    }
                }
            }
        }

        // 5. 将处理好的真实数组返回给前端 ECharts
        data.put("months", months);
        data.put("projectTrend", projectTrend);
        data.put("orderTrend", orderTrend);

        return Result.success(data);
    }
}