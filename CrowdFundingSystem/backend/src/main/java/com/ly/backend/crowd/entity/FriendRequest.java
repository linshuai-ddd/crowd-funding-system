package com.ly.backend.crowd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("friend_request")
public class FriendRequest {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long senderId;
    private Long receiverId;
    private Integer status; // 0-待处理 1-已同意
    private LocalDateTime createTime;

    // 冗余字段，用于前端显示发送人的名字头像 (非数据库字段)
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String senderName;
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String senderAvatar;
}