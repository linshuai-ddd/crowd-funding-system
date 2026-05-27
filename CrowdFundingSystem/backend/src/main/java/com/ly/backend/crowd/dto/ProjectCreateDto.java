package com.ly.backend.crowd.dto;

import com.ly.backend.crowd.entity.ProjectInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 继承 ProjectInfo，自动拥有 projectName, money, day 等字段
 * 同时添加前端分步表单所需的额外字段
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ProjectCreateDto extends ProjectInfo {

    // ================== 扩展字段：身份认证信息 (对应前端步骤1) ==================
    /** 身份类型: personal(个人) / org(机构) */
    private String identityType;

    /** 真实姓名 */
    private String realName;

    /** 身份证号 */
    private String identityNum;

    /** 手机号 */
    private String phone;

    /** 身份证正面图片路径 */
    private String identityImageFront;

    /** 身份证反面图片路径 */
    private String identityImageBack;

    // ================== 扩展字段：项目详情 (对应前端步骤3) ==================
    /** * 项目详情的图文混排数据
     * 前端传过来是 JSON 字符串，例如：[{"type":"text","value":"..."},{"type":"image","value":"..."}]
     */
    private String projectDetailsJson;

    // ================== 扩展字段：回报列表 (对应前端步骤4) ==================
    /** * 接收前端传来的回报设置列表
     * 这里使用 ProjectReturnDto 而不是实体类，结构更清晰
     */
    private List<ProjectReturnDto> returnList;
}