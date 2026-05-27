package com.ly.backend.crowd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("project_comment")
public class ProjectComment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long projectId; // 关联的项目ID
    private Long userId;    // 评论者ID
    private String username;// 评论者用户名 (冗余存储，方便显示)
    private String avatar;  // 评论者头像 (可选)
    private String content; // 评论内容

    private LocalDateTime createTime; // 评论时间
}