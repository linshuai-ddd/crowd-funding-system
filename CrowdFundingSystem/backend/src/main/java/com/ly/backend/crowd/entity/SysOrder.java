package com.ly.backend.crowd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sys_order") // 对应数据库表名 sys_order
public class SysOrder {

    @TableId(type = IdType.INPUT) // 手动生成ID (Snowflake)
    private String id;

    private String orderNum;    // 业务订单号
    private Long projectId;     // 项目ID
    private Long returnId;      // 回报ID
    private Long userId;        // 用户ID

    private BigDecimal amount;  // 支持金额
    private Integer count;      // 支持数量

    private Integer status;     // 状态: 0-待支付, 1-已支付

    private LocalDateTime createTime; // 下单时间

    // ================== 【订单维权与售后字段】 ==================

    /**
     * 是否有问题/纠纷
     * 0: 正常, 1: 有问题 (买家已反馈), 2: 处理完毕
     */
    private Integer isDispute;

    /**
     * 问题描述 / 维权原因
     */
    private String disputeReason;


    // ================== 【物流与履约字段】 ==================

    // 链下实体收货地址
    private String shippingAddress;

    // 物流状态 (如："待发货", "已发货", "已签收", "已退款")
    private String logisticsStatus;

    // 快递公司 (如："顺丰速运")
    private String courierCompany;

    // 物流单号 (整合了重复的 trackingNo)
    private String trackingNumber;

    // 发货时间 (统一使用 LocalDateTime)
    private LocalDateTime deliveryTime;

    // 收货时间 (统一使用 LocalDateTime)
    private LocalDateTime receiveTime;

    // 链上确认收货的交易哈希 (核心存证字段)
    private String receiptTxHash;
}