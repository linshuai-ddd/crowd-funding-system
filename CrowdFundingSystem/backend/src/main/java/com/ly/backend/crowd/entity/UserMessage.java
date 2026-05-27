package com.ly.backend.crowd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user_message")
public class UserMessage {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long senderId;   // 发送者
    private Long receiverId; // 接收者
    private String content;  // 聊天内容

    // ============ 新增的分享功能字段 ============
    private Integer messageType; // 消息类型：0-普通私信, 1-项目分享
    private Long projectId;      // 分享关联的众筹项目ID
    // ============================================

    private LocalDateTime createTime;
}