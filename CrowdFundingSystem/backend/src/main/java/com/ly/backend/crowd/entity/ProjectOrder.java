package com.ly.backend.crowd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("project_order")
public class ProjectOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNum;   // 订单号
    private Long userId;       // 谁支持的
    private Long projectId;    // 支持了哪个项目
    private Long returnId;     // 选了哪个回报
    private BigDecimal amount; // 金额
    private Integer count;     // 数量
    private LocalDateTime createTime;
}