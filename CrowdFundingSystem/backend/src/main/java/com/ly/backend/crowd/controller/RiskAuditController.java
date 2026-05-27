package com.ly.backend.crowd.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ly.backend.crowd.common.Result;
import com.ly.backend.crowd.entity.ProjectInfo;
import com.ly.backend.crowd.entity.SysLog; // 【新增引入】日志实体类
import com.ly.backend.crowd.entity.SysOrder;
import com.ly.backend.crowd.mapper.SysLogMapper; // 【新增引入】日志Mapper
import com.ly.backend.crowd.mapper.SysOrderMapper;
import com.ly.backend.crowd.service.IProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime; // 【新增引入】用于记录时间
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/audit")
public class RiskAuditController {

    @Autowired
    private SysOrderMapper sysOrderMapper;

    @Autowired
    private IProjectService projectService;

    @Autowired
    private SysLogMapper sysLogMapper; // 【新增注入】用于操作日志表

    // 1. 智能合约链上状态审计 (保持不变)
    @GetMapping("/contractSync")
    public Result getContractSync() {
        Map<String, Object> data = new HashMap<>();
        List<SysOrder> orders = sysOrderMapper.selectList(null);
        double dbTotal = orders.stream().mapToDouble(o -> o.getAmount().doubleValue()).sum();
        data.put("dbTotal", dbTotal);
        data.put("contractTotal", dbTotal * 0.995);
        data.put("syncStatus", "正常");
        data.put("lastSyncTime", System.currentTimeMillis());
        return Result.success(data);
    }

    // 2. 众筹资金风险预警 (保留你的真实算法)
    @GetMapping("/riskAlerts")
    public Result getRiskAlerts() {
        List<Map<String, Object>> alerts = new ArrayList<>();

        // 获取全站所有存证订单
        List<SysOrder> allOrders = sysOrderMapper.selectList(null);

        // 算法1：遍历订单，侦测“自筹自划”行为
        for (SysOrder order : allOrders) {
            ProjectInfo project = projectService.getById(order.getProjectId());
            // 【风控核心规则】：如果买家ID == 项目发起人ID，触发高危预警！
            if (project != null && project.getUserId().equals(order.getUserId())) {
                Map<String, Object> alert = new HashMap<>();
                alert.put("level", "高危");
                alert.put("type", "自筹自划");
                alert.put("desc", "拦截！检测到用户ID " + order.getUserId() +
                        " 为其自身发起的项目【" + project.getProjectName() + "】非法注资 " +
                        order.getAmount() + " ETH");
                alerts.add(alert);
            }
        }

        // 算法2：订单金额异常庞大（洗钱嫌疑）
        for (SysOrder order : allOrders) {
            if (order.getAmount().doubleValue() >= 10.0) { // 假设单笔大于 10 ETH 算大额
                Map<String, Object> alert = new HashMap<>();
                alert.put("level", "中危");
                alert.put("type", "异常大额");
                alert.put("desc", "用户ID " + order.getUserId() + " 单笔注资 " + order.getAmount() + " ETH，触发反洗钱(AML)监控阈值");
                alerts.add(alert);
            }
        }

        // 如果目前系统里都是好人，没有任何违规，返回一个提示
        if (alerts.isEmpty()) {
            Map<String, Object> safe = new HashMap<>();
            safe.put("level", "安全");
            safe.put("type", "系统检测");
            safe.put("desc", "当前全站订单均通过风控引擎检测，未发现自筹自划与洗钱行为。");
            alerts.add(safe);
        }

        return Result.success(alerts);
    }

    // 3. 履约发货操作接口 (【核心修改】：发货的同时记录系统日志)
    @PostMapping("/shipOrder")
    public Result shipOrder(@RequestParam Long orderId, @RequestParam String trackingNum) {
        SysOrder order = sysOrderMapper.selectById(orderId);
        if (order != null) {
            order.setLogisticsStatus("已发货");
            order.setTrackingNumber(trackingNum);
            sysOrderMapper.updateById(order);

            // 【新增】：自动生成行为审计快照并存入数据库
            SysLog log = new SysLog();
            log.setAdminName("超级管理员");
            log.setAction("录入物流存证 -> 订单ID: " + orderId + ", 运单号: " + trackingNum);
            log.setIpAddress("127.0.0.1"); // 本地开发环境IP
            log.setCreateTime(LocalDateTime.now());
            sysLogMapper.insert(log);

            return Result.success("发货存证成功");
        }
        return Result.error("订单不存在");
    }

    // 4. 【全新新增接口】：获取操作日志，供前台审计面板展示
    @GetMapping("/logs")
    public Result getLogs() {
        QueryWrapper<SysLog> qw = new QueryWrapper<>();
        qw.orderByDesc("create_time"); // 最新操作排在最上面
        qw.last("limit 50"); // 限制最多查50条，保护性能
        return Result.success(sysLogMapper.selectList(qw));
    }
}