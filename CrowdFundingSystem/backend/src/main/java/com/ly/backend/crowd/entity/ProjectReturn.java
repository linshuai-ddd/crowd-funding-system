package com.ly.backend.crowd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("project_return")
public class ProjectReturn {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long projectId;     // 关联的项目ID

    private Integer type;       // 0-实物回报, 1-虚拟物品回报

    // ================= 新增字段 =================
    private String title;       // 回报标题 (新增)
    // ===========================================

    private BigDecimal supportMoney; // 支持金额
    private String content;     // 回报内容
    private Integer count;      // 限制数量 (0代表不限)
    private Integer signalPurchase; // 单笔限购
    private Integer purchase;   // 已购数量

    private Integer freight;    // 运费
    private Integer invoice;    // 是否开发票 (0-不开发票, 1-开发票)

    /** * 回报时间 (项目结束后X天)
     * 建议与 DTO 保持一致使用 returnDays
     * 如果数据库列名是 return_date，MyBatisPlus 默认驼峰转下划线会找 return_days
     * 请检查数据库列名是否一致
     */
    private Integer returnDays;

    private Integer currentCount; // 当前已支持数量
}