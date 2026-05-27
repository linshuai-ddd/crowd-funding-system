package com.ly.backend.crowd.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProjectReturnDto {
    /** 回报类型: 0=实物回报(需邮寄), 1=虚拟回报(无需邮寄) */
    private Integer type;

    /** 支持金额 (ETH) */
    private BigDecimal supportMoney;

    /** 回报标题 (例如：早鸟档) */
    private String title;

    /** 回报详细内容 */
    private String content;

    /** 回报时间 (项目结束后 X 天发货) */
    private Integer returnDays;

    /** 运费 (0为包邮) */
    private Integer freight;

    /** 限额数量 (0为不限制) */
    private Integer count;

    /** 单笔限购 (可选字段) */
    private Integer signalPurchase;

    /** 已购数量 (可选字段) */
    private Integer purchase;
}