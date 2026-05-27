package com.ly.backend.crowd.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ly.backend.crowd.common.Result;
import com.ly.backend.crowd.entity.ProjectComment;
import com.ly.backend.crowd.entity.SysUser;
import com.ly.backend.crowd.mapper.ProjectCommentMapper;
import com.ly.backend.crowd.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/comment")
public class CommentController {

    @Autowired
    private ProjectCommentMapper commentMapper;

    // 【新增】为了查验用户状态，引入 UserService
    @Autowired
    private IUserService userService;

    // 发布评论
    @PostMapping("/add")
    public Result<String> add(@RequestBody ProjectComment comment) {
        // 【新增核心拦截】：发表评论前，先查验账号状态
        if (comment.getUserId() != null) {
            SysUser user = userService.getById(comment.getUserId());
            if (user != null && user.getStatus() != null && user.getStatus() == 1) {
                return Result.error("您已被禁言，无法发布评论！");
            }
        }

        comment.setCreateTime(LocalDateTime.now());
        commentMapper.insert(comment);
        return Result.success("评论成功");
    }

    // 获取某项目的评论列表
    @GetMapping("/list/{projectId}")
    public Result<List<ProjectComment>> list(@PathVariable Long projectId) {
        QueryWrapper<ProjectComment> qw = new QueryWrapper<>();
        qw.eq("project_id", projectId);
        qw.orderByDesc("create_time");
        return Result.success(commentMapper.selectList(qw));
    }

    // 获取全量评论（给后台管理用）
    @GetMapping("/list/all")
    public Result<List<ProjectComment>> listAll() {
        QueryWrapper<ProjectComment> qw = new QueryWrapper<>();
        qw.orderByDesc("create_time");
        return Result.success(commentMapper.selectList(qw));
    }

    // 删除评论
    @PostMapping("/delete")
    public Result<String> delete(@RequestParam Long id) {
        return commentMapper.deleteById(id) > 0 ? Result.success("删除成功") : Result.error("操作失败");
    }
}