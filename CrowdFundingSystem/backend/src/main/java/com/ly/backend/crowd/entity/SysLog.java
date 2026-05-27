package com.ly.backend.crowd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;

public class SysLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String adminName;
    private String action;
    private String ipAddress;
    private LocalDateTime createTime;

    // Getter 和 Setter (如果你的项目有 @Data 注解，把这些 get/set 删掉，在类名上加 @Data 即可)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAdminName() { return adminName; }
    public void setAdminName(String adminName) { this.adminName = adminName; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}