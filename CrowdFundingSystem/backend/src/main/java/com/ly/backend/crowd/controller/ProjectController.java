package com.ly.backend.crowd.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ly.backend.crowd.common.Result;
import com.ly.backend.crowd.dto.ProjectCreateDto;
import com.ly.backend.crowd.dto.ProjectDetailVo;
import com.ly.backend.crowd.entity.*;
import com.ly.backend.crowd.mapper.*;
import com.ly.backend.crowd.service.IProjectService;
import com.ly.backend.crowd.service.ISysOrderService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/project")
public class ProjectController {

    @Autowired private IProjectService projectService;
    @Autowired private ISysOrderService orderService;

    // Mapper 注入 (用于清理关联表)
    @Autowired private ProjectReturnMapper returnMapper;
    @Autowired private ProjectLikeMapper likeMapper;
    @Autowired private ProjectFavoriteMapper favoriteMapper;

    // 如果你没有创建这两个Mapper，请注释掉或报错时删除
    @Autowired(required = false) private ProjectCommentMapper commentMapper;
    // ==========================================
    //  12. 用户主动下架项目 (仅改状态)
    // ==========================================
    @PostMapping("/offline")
    public Result<String> offlineProject(@RequestParam Long projectId, @RequestParam Long userId, @RequestParam String reason) {
        ProjectInfo project = projectService.getById(projectId);
        if (project == null) return Result.error("项目不存在");

        if (!project.getUserId().equals(userId)) return Result.error("无权操作此项目");

        // 只有未开始(0)和众筹中(1)的项目可以下架
        if (project.getStatus() != 0 && project.getStatus() != 1) {
            return Result.error("当前状态无法下架");
        }

        // 注意：资金退款逻辑应由前端调用智能合约完成！后端仅负责更新状态。
        project.setStatus(3); // 3: 失败/下架
        project.setAuditMsg("用户主动下架。理由：" + reason);
        projectService.updateById(project);

        return Result.success("项目已标记为下架 (请确保已在前端触发链上取消)");
    }

    // ==========================================
    //  10. 管理员删除项目 (级联清理数据库)
    // ==========================================
    @PostMapping("/delete")
    @Transactional(rollbackFor = Exception.class)
    public Result<String> delete(@RequestParam Long id) {
        // 【重要】后端不再操作余额！只负责清理 MySQL 数据。
        // 前端确认链上 cancelProject 成功后，调用此接口清理垃圾数据。

        // 1. 删除关联表数据 (级联清理)

        // 1.1 删除订单
        orderService.remove(new QueryWrapper<SysOrder>().eq("project_id", id));

        // 1.2 删除评论 (如果Mapper存在)
        if (commentMapper != null) {
            commentMapper.delete(new QueryWrapper<ProjectComment>().eq("project_id", id));
        }


        // 1.4 删除点赞、收藏、回报
        likeMapper.delete(new QueryWrapper<ProjectLike>().eq("project_id", id));
        favoriteMapper.delete(new QueryWrapper<ProjectFavorite>().eq("project_id", id));
        returnMapper.delete(new QueryWrapper<ProjectReturn>().eq("project_id", id));

        // 2. 最后删除项目本身
        boolean success = projectService.removeById(id);

        if (success) {
            return Result.success("本地数据库已清理完毕");
        } else {
            return Result.error("删除失败");
        }
    }

    // ==========================================
    //  其他接口 (保持不变)
    // ==========================================

    @PostMapping("/create")
    public Result<String> create(@RequestBody ProjectCreateDto dto) {
        if (dto.getUserId() == null) return Result.error("未获取到用户信息");
        try {
            projectService.createProject(dto);
            return Result.success("项目提交成功，请等待审核");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("提交失败：" + e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<List<ProjectInfo>> list(@RequestParam(defaultValue = "all") String type) {
        QueryWrapper<ProjectInfo> qw = new QueryWrapper<>();
        qw.orderByDesc("create_time");
        qw.in("status", 1, 2);
        if (!"all".equals(type)) qw.eq("project_category", type);
        return Result.success(projectService.list(qw));
    }

    @GetMapping("/detail/{id}")
    public Result<ProjectDetailVo> detail(@PathVariable Long id) {
        ProjectInfo project = projectService.getById(id);
        if (project == null) return Result.error("项目不存在");
        QueryWrapper<ProjectReturn> qw = new QueryWrapper<>();
        qw.eq("project_id", id);
        List<ProjectReturn> returnList = returnMapper.selectList(qw);
        ProjectDetailVo vo = new ProjectDetailVo();
        BeanUtils.copyProperties(project, vo);
        vo.setReturnList(returnList);
        return Result.success(vo);
    }

    @GetMapping("/relation")
    public Result<Map<String, Boolean>> getRelation(@RequestParam Long userId, @RequestParam Long projectId) {
        Map<String, Boolean> map = new HashMap<>();
        Long likeCount = likeMapper.selectCount(new QueryWrapper<ProjectLike>().eq("user_id", userId).eq("project_id", projectId));
        map.put("isLiked", likeCount > 0);
        Long favCount = favoriteMapper.selectCount(new QueryWrapper<ProjectFavorite>().eq("user_id", userId).eq("project_id", projectId));
        map.put("isFavorited", favCount > 0);
        return Result.success(map);
    }

    @PostMapping("/like")
    public Result<String> toggleLike(@RequestParam Long userId, @RequestParam Long projectId) {
        QueryWrapper<ProjectLike> qw = new QueryWrapper<>();
        qw.eq("user_id", userId).eq("project_id", projectId);
        if (likeMapper.delete(qw) > 0) return Result.success("取消点赞");
        ProjectLike like = new ProjectLike(); like.setUserId(userId); like.setProjectId(projectId); like.setCreateTime(LocalDateTime.now());
        likeMapper.insert(like);
        return Result.success("点赞成功");
    }

    @PostMapping("/favorite")
    public Result<String> toggleFavorite(@RequestParam Long userId, @RequestParam Long projectId) {
        QueryWrapper<ProjectFavorite> qw = new QueryWrapper<>();
        qw.eq("user_id", userId).eq("project_id", projectId);
        if (favoriteMapper.delete(qw) > 0) return Result.success("取消收藏");
        ProjectFavorite fav = new ProjectFavorite(); fav.setUserId(userId); fav.setProjectId(projectId); fav.setCreateTime(LocalDateTime.now());
        favoriteMapper.insert(fav);
        return Result.success("收藏成功");
    }

    @GetMapping("/list/all")
    public Result<List<ProjectInfo>> listAll() {
        QueryWrapper<ProjectInfo> qw = new QueryWrapper<>();
        qw.orderByDesc("create_time");
        return Result.success(projectService.list(qw));
    }

    @PostMapping("/updateStatus")
    public Result<String> updateStatus(@RequestBody ProjectInfo project) {
        boolean success = projectService.updateById(project);
        return success ? Result.success("审核状态更新成功") : Result.error("操作失败");
    }

    @GetMapping("/list/my")
    public Result<List<ProjectInfo>> getMyProjects(@RequestParam Long userId) {
        QueryWrapper<ProjectInfo> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.orderByDesc("create_time");
        return Result.success(projectService.list(wrapper));
    }

    @GetMapping("/list/hot")
    public Result<List<ProjectInfo>> getHotProjects() {
        QueryWrapper<ProjectInfo> wrapper = new QueryWrapper<>();
        wrapper.in("status", 1, 2);
        wrapper.orderByDesc("support_count");
        wrapper.last("LIMIT 6");
        return Result.success(projectService.list(wrapper));
    }

    @GetMapping("/search")
    public Result<List<ProjectInfo>> search(@RequestParam String keyword) {
        QueryWrapper<ProjectInfo> qw = new QueryWrapper<>();
        qw.like("project_name", keyword);
        qw.in("status", 1, 2);
        qw.last("LIMIT 10");
        return Result.success(projectService.list(qw));
    }

    // ==========================================
    //  13. 普通用户提交下架申请
    // ==========================================
    @PostMapping("/request-offline")
    public Result<String> requestOffline(@RequestParam Long projectId, @RequestParam Long userId, @RequestParam String reason) {
        ProjectInfo project = projectService.getById(projectId);
        if (project == null) return Result.error("项目不存在");

        if (!project.getUserId().equals(userId)) return Result.error("无权操作此项目");

        project.setAuditMsg("【下架申请-待审核】理由: " + reason);
        projectService.updateById(project);

        return Result.success("下架申请已提交，请等待管理员审核");
    }

    // ==========================================
    //  14. 管理员查看待审核的下架申请列表
    // ==========================================
    @GetMapping("/pending-offline")
    public Result<List<ProjectInfo>> pendingOffline() {
        QueryWrapper<ProjectInfo> qw = new QueryWrapper<>();
        qw.like("audit_msg", "【下架申请-待审核】");
        qw.orderByDesc("create_time");
        return Result.success(projectService.list(qw));
    }

    // ==========================================
    //  15. 管理员批准/拒绝下架申请
    // ==========================================
    @PostMapping("/approve-offline")
    public Result<String> approveOffline(@RequestParam Long projectId, @RequestParam Boolean approved, @RequestParam(required = false) String adminMsg) {
        ProjectInfo project = projectService.getById(projectId);
        if (project == null) return Result.error("项目不存在");

        String msgSuffix = (adminMsg != null && !adminMsg.isEmpty()) ? adminMsg : "";

        if (approved) {
            project.setStatus(3);
            project.setAuditMsg("管理员已通过下架申请。原因: " + msgSuffix);
            projectService.updateById(project);
            return Result.success("已通过下架申请，项目已下架");
        } else {
            project.setAuditMsg("管理员已拒绝下架申请。原因: " + msgSuffix);
            projectService.updateById(project);
            return Result.success("已拒绝下架申请");
        }
    }
}