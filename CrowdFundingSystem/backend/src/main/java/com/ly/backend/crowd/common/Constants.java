package com.ly.backend.crowd.common;

public class Constants {

    // ================== 用户角色常量 ==================
    /** 普通用户角色标识 */
    public static final String ROLE_USER = "user";

    /** 管理员角色标识 */
    public static final String ROLE_ADMIN = "admin";

    // ================== 项目状态常量 ==================
    /** 项目状态：待审核 */
    public static final Integer PROJECT_STATUS_AUDIT = 0;

    /** 项目状态：众筹中 */
    public static final Integer PROJECT_STATUS_FUNDING = 1;

    /** 项目状态：众筹成功 */
    public static final Integer PROJECT_STATUS_SUCCESS = 2;

    /** 项目状态：众筹失败 */
    public static final Integer PROJECT_STATUS_FAIL = 3;

    // ================== 返回码常量 (可选) ==================
    public static final String CODE_200 = "200";
    public static final String CODE_500 = "500";
}