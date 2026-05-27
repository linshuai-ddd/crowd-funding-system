package com.ly.backend.crowd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("project_info")
public class ProjectInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;        // 发起人ID
    private String projectName; // 项目名称
    private String projectDescription; // 项目简介
    private BigDecimal money;   // 筹集金额
    private Integer day;        // 筹集天数
    private Integer status;     // 0-即将开始, 1-众筹中, 2-众筹成功, 3-众筹失败

    private String deployDate;  // 预计发布日期
    private BigDecimal currentAmount; // 当前筹集到的金额
    private Integer supportCount;     // 支持人数

    private String headerImage; // 头部图片
    private String detailsImage;// 旧的详情图字段 (保留以防报错，新功能主要用下面的 json)

    private LocalDateTime createTime; // 创建时间

    // ==========================================
    //  新增字段 (对应数据库修改)
    // ==========================================

    /** 身份类型: personal(个人) / org(机构) */
    private String identityType;

    /** 真实姓名 */
    private String realName;

    /** 身份证号 */
    private String identityNum;

    /** 手机号 */
    private String phone;

    /** 身份证正面图片 */
    private String identityImageFront;

    /** 身份证反面图片 */
    private String identityImageBack;

    /** 项目分类: 公益/农业/出版等 */
    private String projectCategory;

    /** 项目详情 JSON 字符串 (存储图文混排数据) */
    private String projectDetailsJson;
    /**
     * 审核信息 / 下架原因
     */
    private String auditMsg;
}