package com.ly.backend.crowd.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ly.backend.crowd.common.Result;
import com.ly.backend.crowd.entity.ProjectInfo;
import com.ly.backend.crowd.entity.SysOrder;
import com.ly.backend.crowd.service.IProjectService;
import com.ly.backend.crowd.service.ISysOrderService;
import lombok.Data;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
// 【关键修改】这里改成 "/sys/order"，避开和 OrderController 的冲突
@RequestMapping("/sys/order")
public class SysOrderController {

    @Autowired
    private ISysOrderService orderService;

    @Autowired
    private IProjectService projectService;

    // 1. 获取所有订单列表 (管理员用)
    // 现在的访问路径变成了: /sys/order/list/all
    @GetMapping("/list/all")
    public Result<List<OrderVo>> listAll() {
        QueryWrapper<SysOrder> qw = new QueryWrapper<>();
        qw.orderByDesc("create_time");
        List<SysOrder> orderList = orderService.list(qw);

        List<OrderVo> voList = new ArrayList<>();
        for (SysOrder order : orderList) {
            OrderVo vo = new OrderVo();
            BeanUtils.copyProperties(order, vo);

            ProjectInfo project = projectService.getById(order.getProjectId());
            if (project != null) {
                vo.setProjectName(project.getProjectName());
            } else {
                vo.setProjectName("项目已删除");
            }
            voList.add(vo);
        }
        return Result.success(voList);
    }

    // 2. 删除订单接口
    // 现在的访问路径变成了: /sys/order/delete
    @PostMapping("/delete")
    public Result<String> delete(@RequestParam Long id) {
        boolean success = orderService.removeById(id);
        if (success) {
            return Result.success("订单删除成功");
        } else {
            return Result.error("删除失败，订单可能不存在");
        }
    }

    @Data
    static class OrderVo extends SysOrder {
        private String projectName;
    }
}