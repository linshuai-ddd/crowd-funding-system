package com.ly.backend.crowd.dto;

import lombok.Data;
import java.util.List;

@Data
public class ShareDTO {
    private Long senderId;           // 当前登录用户(发送者)的ID
    private Long projectId;          // 要分享的众筹项目ID
    private List<Long> receiverIds;  // 前端勾选的好友ID集合 (如: [2, 5, 8])
    private String content;          // 分享时的附言内容
}