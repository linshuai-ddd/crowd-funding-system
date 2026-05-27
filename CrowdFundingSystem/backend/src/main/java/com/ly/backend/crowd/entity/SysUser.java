package com.ly.backend.crowd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    // 密码
    private String password;

    // 真实姓名
    private String realName;

    // 身份证号
    private String idCard;

    // 【关键】数据库字段是 phone，这里保持 phone
    // 用于好友搜索
    private String phone;

    // 绑定的区块链钱包地址
    private String walletAddress;

    private String avatar;
    private String bio;

    /**
     * 角色: "user" (普通用户), "admin" (管理员)
     */
    private String role;

    // 创建时间
    private LocalDateTime createTime;
    /**
     * 用户余额 (用于接收退款)
     */
    private BigDecimal balance;
    // 账号状态：0正常，1封禁
    private Integer status;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}