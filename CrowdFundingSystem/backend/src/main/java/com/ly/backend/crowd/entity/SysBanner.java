package com.ly.backend.crowd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_banner")
public class SysBanner {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String imageUrl; // 图片路径
    private String title;    // 主标题
    private String subtitle; // 副标题
    private String link;     // 跳转链接
    private Integer sort;    // 排序权重
    private Integer status;  // 状态：0-隐藏，1-显示
}