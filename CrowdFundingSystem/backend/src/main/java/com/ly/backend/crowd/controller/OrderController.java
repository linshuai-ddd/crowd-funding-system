package com.ly.backend.crowd.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ly.backend.crowd.common.Result;
import com.ly.backend.crowd.entity.ProjectInfo;
import com.ly.backend.crowd.entity.SysLog;
import com.ly.backend.crowd.entity.SysOrder;
import com.ly.backend.crowd.mapper.SysLogMapper;
import com.ly.backend.crowd.mapper.SysOrderMapper;
import com.ly.backend.crowd.service.IProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired private SysOrderMapper orderMapper;
    @Autowired private IProjectService projectService;
    @Autowired private SysLogMapper sysLogMapper;

    // ==================== 【管理员后台功能】 ====================

    @GetMapping("/list/all")
    public Result<List<SysOrder>> listAll() {
        QueryWrapper<SysOrder> qw = new QueryWrapper<>();
        qw.orderByDesc("create_time");
        return Result.success(orderMapper.selectList(qw));
    }

    /**
     * 【新增】管理员对物流信息进行真实性核验存证
     */
    @PostMapping("/admin/verifyLogistics")
    public Result<String> verifyLogistics(@RequestParam String orderId) {
        SysOrder order = orderMapper.selectById(orderId);
        if (order == null) return Result.error("订单不存在");

        SysLog log = new SysLog();
        log.setAdminName("系统管理员");
        log.setAction("管理员审计物流 -> 订单ID: " + orderId + "，物流商: " + order.getCourierCompany() + "，核验单号: " + order.getTrackingNumber());
        log.setIpAddress("Admin Node");
        log.setCreateTime(LocalDateTime.now());
        sysLogMapper.insert(log);

        return Result.success("管理员核验存证已记录");
    }

    @PostMapping("/delete")
    public Result<String> delete(@RequestParam String id) {
        return orderMapper.deleteById(id) > 0 ? Result.success("删除成功") : Result.error("删除失败");
    }

    // ==================== 【买家/支持者 前台功能】 ====================

    @PostMapping("/add")
    public Result<String> addOrder(@RequestBody SysOrder order) {
        // 1. 生成并保存订单存证
        order.setId(String.valueOf(System.currentTimeMillis()) + (int)(Math.random() * 1000));
        order.setOrderNum(UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase());
        order.setLogisticsStatus("待发货");
        order.setStatus(1); // 默认已支付
        order.setIsDispute(0); // 默认无纠纷
        order.setCreateTime(LocalDateTime.now());
        orderMapper.insert(order);

        // 2. 同步更新项目表（ProjectInfo）的进度数据
        ProjectInfo project = projectService.getById(order.getProjectId());
        if (project != null) {
            Integer oldCount = project.getSupportCount() == null ? 0 : project.getSupportCount();
            project.setSupportCount(oldCount + 1);

            double currentAmt = project.getCurrentAmount() == null ? 0.0 : project.getCurrentAmount().doubleValue();
            double orderAmt = order.getAmount() == null ? 0.0 : order.getAmount().doubleValue();

            BigDecimal b1 = new BigDecimal(String.valueOf(currentAmt));
            BigDecimal b2 = new BigDecimal(String.valueOf(orderAmt));

            project.setCurrentAmount(BigDecimal.valueOf(b1.add(b2).doubleValue()));
            projectService.updateById(project);
        }

        return Result.success("链上注资记录存证成功，项目进度已同步");
    }

    @GetMapping("/my")
    public Result<List<Map<String, Object>>> getMyOrders(@RequestParam Long userId) {
        QueryWrapper<SysOrder> qw = new QueryWrapper<>();
        qw.eq("user_id", userId).orderByDesc("create_time");
        List<SysOrder> orders = orderMapper.selectList(qw);

        List<Map<String, Object>> resultList = new ArrayList<>();
        for (SysOrder order : orders) {
            Map<String, Object> map = new HashMap<>();
            map.put("order", order);
            ProjectInfo project = projectService.getById(order.getProjectId());
            map.put("project", project);
            resultList.add(map);
        }
        return Result.success(resultList);
    }

    @PostMapping("/updateAddress")
    public Result<String> updateAddress(@RequestParam String orderId, @RequestParam String address) {
        SysOrder order = orderMapper.selectById(orderId);
        if (order == null) return Result.error("订单不存在");

        if ("已发货".equals(order.getLogisticsStatus()) || "已签收".equals(order.getLogisticsStatus())) {
            return Result.error("项目方已发货，无法修改链下配送实体地址！");
        }
        if ("已退款".equals(order.getLogisticsStatus())) {
            return Result.error("该订单已退款，无法修改地址！");
        }

        order.setShippingAddress(address);
        orderMapper.updateById(order);
        return Result.success("配送地址更新成功");
    }

    @PostMapping("/refund")
    public Result<String> triggerRefund(@RequestParam String orderId) {
        SysOrder order = orderMapper.selectById(orderId);
        if (order == null) return Result.error("订单凭证异常");

        ProjectInfo project = projectService.getById(order.getProjectId());
        if (project == null || project.getStatus() != 3) {
            return Result.error("仅当众筹项目被标记为【失败】时，方可触发合约退款");
        }

        if ("已退款".equals(order.getLogisticsStatus())) {
            return Result.error("该笔资产已完成退款，请勿重复调用合约");
        }

        order.setLogisticsStatus("已退款");
        orderMapper.updateById(order);

        SysLog log = new SysLog();
        log.setAdminName("智能合约系统");
        log.setAction("触发退款 -> 订单ID: " + orderId + ", 金额: " + order.getAmount() + " ETH 已退回");
        log.setIpAddress("Blockchain Node");
        log.setCreateTime(LocalDateTime.now());
        sysLogMapper.insert(log);

        return Result.success("智能合约 Refund 接口调用成功，资产已按原路径退回");
    }

    @PostMapping("/dispute")
    public Result<String> submitDispute(@RequestParam String orderId, @RequestParam String reason) {
        SysOrder order = orderMapper.selectById(orderId);
        if (order == null) return Result.error("订单不存在");

        if (order.getIsDispute() != null && order.getIsDispute() == 1) {
            return Result.error("您已提交过维权申诉，请等待社区仲裁节点处理");
        }

        order.setIsDispute(1);
        order.setDisputeReason(reason);
        orderMapper.updateById(order);

        SysLog log = new SysLog();
        log.setAdminName("用户维权节点");
        log.setAction("发起链下存证仲裁 -> 订单ID: " + orderId + "，原因：" + reason);
        log.setIpAddress("User Client Node");
        log.setCreateTime(LocalDateTime.now());
        sysLogMapper.insert(log);

        return Result.success("维权申诉已上链提交，系统已冻结项目方资金结算池");
    }

    /**
     * 用户确认收货接口
     */
    @PostMapping("/confirmReceive")
    public Result<String> confirmReceive(@RequestParam String orderId,
                                         @RequestParam(required = false) String txHash) {
        SysOrder order = orderMapper.selectById(orderId);
        if (order == null) return Result.error("订单不存在");

        if (!"已发货".equals(order.getLogisticsStatus())) {
            return Result.error("订单尚未发货或已处理完结");
        }

        order.setLogisticsStatus("已签收");
        order.setReceiveTime(LocalDateTime.now());
        if (txHash != null && !txHash.isEmpty()) {
            order.setReceiptTxHash(txHash);
        }
        orderMapper.updateById(order);

        SysLog log = new SysLog();
        log.setAdminName("用户支持者节点");
        log.setAction("确认收货 -> 订单ID: " + orderId + ", 链上哈希: " + (txHash != null ? txHash : "暂无"));
        log.setIpAddress("User Client Node");
        log.setCreateTime(LocalDateTime.now());
        sysLogMapper.insert(log);

        return Result.success("收货确认成功，智能合约资金已解锁拨付给项目方");
    }

    // ==================== 【卖家/发起人 履约与售后处理功能】 ====================

    /**
     * 发起人发货接口 (新增商家权限校验)
     */
    @PostMapping("/ship")
    public Result<String> shipOrder(@RequestParam String orderId,
                                    @RequestParam String courierCompany,
                                    @RequestParam String trackingNumber,
                                    @RequestParam Long userId) { // 必须验证当前操作人身份
        SysOrder order = orderMapper.selectById(orderId);
        if (order == null) return Result.error("订单不存在");

        // 核心校验：只有该项目的拥有者才能发货
        ProjectInfo project = projectService.getById(order.getProjectId());
        if (project == null || !project.getUserId().equals(userId)) {
            return Result.error("权限拒绝：您不是该项目的发起人，无法进行发货操作");
        }

        if (!"待发货".equals(order.getLogisticsStatus())) {
            return Result.error("当前状态无法发货：" + order.getLogisticsStatus());
        }

        order.setLogisticsStatus("已发货");
        order.setCourierCompany(courierCompany);
        order.setTrackingNumber(trackingNumber);
        order.setDeliveryTime(LocalDateTime.now());
        orderMapper.updateById(order);

        SysLog log = new SysLog();
        log.setAdminName("项目发起方");
        log.setAction("商家发货存证 -> 订单号: " + order.getOrderNum() + ", 物流: " + courierCompany + " 单号: " + trackingNumber);
        log.setIpAddress("Project Owner Node");
        log.setCreateTime(LocalDateTime.now());
        sysLogMapper.insert(log);

        return Result.success("发货成功");
    }

    @GetMapping("/list/dispute")
    public Result<List<Map<String, Object>>> getDisputeList(@RequestParam Long userId) {
        QueryWrapper<ProjectInfo> projectQw = new QueryWrapper<>();
        projectQw.eq("user_id", userId);
        List<ProjectInfo> myProjects = projectService.list(projectQw);

        if (myProjects.isEmpty()) {
            return Result.success(new ArrayList<>());
        }

        List<Long> projectIds = new ArrayList<>();
        Map<Long, String> projectNameMap = new HashMap<>();
        for (ProjectInfo p : myProjects) {
            projectIds.add(p.getId());
            projectNameMap.put(p.getId(), p.getProjectName());
        }

        QueryWrapper<SysOrder> orderQw = new QueryWrapper<>();
        orderQw.in("project_id", projectIds);

        // 【核心修改】：删除了 orderQw.eq("is_dispute", 1); 这一行，不再过滤掉正常订单

        orderQw.orderByDesc("create_time");
        List<SysOrder> disputeOrders = orderMapper.selectList(orderQw);

        List<Map<String, Object>> result = new ArrayList<>();
        for (SysOrder order : disputeOrders) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", order.getId());
            map.put("orderNum", order.getOrderNum());
            map.put("projectName", projectNameMap.getOrDefault(order.getProjectId(), "未知项目"));
            map.put("amount", order.getAmount());
            map.put("userId", order.getUserId());
            map.put("createTime", order.getCreateTime());
            map.put("disputeReason", order.getDisputeReason());
            // 补充返回物流状态，方便前端判断
            map.put("logisticsStatus", order.getLogisticsStatus());
            result.add(map);
        }

        return Result.success(result);
    }

    /**
     * 审核纠纷退款 (新增商家权限校验)
     */
    @PostMapping("/audit")
    public Result<String> auditDispute(@RequestParam String orderId, @RequestParam Boolean pass, @RequestParam Long userId) {
        SysOrder order = orderMapper.selectById(orderId);
        if (order == null) return Result.error("订单不存在");

        ProjectInfo project = projectService.getById(order.getProjectId());
        if (project == null || !project.getUserId().equals(userId)) {
            return Result.error("权限拒绝：您不是该项目的发起人");
        }

        SysLog log = new SysLog();
        log.setAdminName("项目发起方");
        log.setIpAddress("Project Owner Node");
        log.setCreateTime(LocalDateTime.now());

        if (pass) {
            order.setLogisticsStatus("已退款");
            order.setIsDispute(2);
            log.setAction("同意买家退款请求 -> 订单ID: " + orderId + "，合约退回金额: " + order.getAmount());
        } else {
            order.setIsDispute(0);
            order.setDisputeReason("");
            log.setAction("驳回买家退款请求 -> 订单ID: " + orderId);
        }

        orderMapper.updateById(order);
        sysLogMapper.insert(log);

        return Result.success("售后维权处理完成");
    }
}