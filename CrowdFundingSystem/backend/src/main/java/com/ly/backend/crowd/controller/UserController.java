package com.ly.backend.crowd.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ly.backend.crowd.common.Result;
import com.ly.backend.crowd.dto.LoginDto;
import com.ly.backend.crowd.dto.RegisterDto;
import com.ly.backend.crowd.entity.*;
import com.ly.backend.crowd.mapper.ProjectFavoriteMapper;
import com.ly.backend.crowd.mapper.ProjectLikeMapper;
import com.ly.backend.crowd.mapper.UserFollowMapper;
import com.ly.backend.crowd.service.IProjectService;
import com.ly.backend.crowd.service.IUserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired private IUserService userService;
    @Autowired private UserFollowMapper followMapper;
    @Autowired private IProjectService projectService;
    @Autowired private ProjectLikeMapper likeMapper;       // 点赞Mapper
    @Autowired private ProjectFavoriteMapper favoriteMapper; // 收藏Mapper

    // 1. 登录
    @PostMapping("/login")
    public Result<SysUser> login(@RequestBody LoginDto loginDto) {
        if (!StringUtils.hasText(loginDto.getUuid()) || !StringUtils.hasText(loginDto.getCaptcha())) {
            return Result.error("请输入验证码");
        }
        String serverCode = CaptchaController.CAPTCHA_STORE.get(loginDto.getUuid());
        if (serverCode == null) return Result.error("验证码已失效");
        if (!serverCode.equalsIgnoreCase(loginDto.getCaptcha())) return Result.error("验证码错误");
        CaptchaController.CAPTCHA_STORE.remove(loginDto.getUuid());

        QueryWrapper<SysUser> wrapper = new QueryWrapper<>();
        wrapper.and(w -> w.eq("username", loginDto.getUsername()).or().eq("phone", loginDto.getUsername()));

        SysUser user = userService.getOne(wrapper);

        // 【新增核心拦截】：如果用户存在，且状态为 1（已封禁），直接踢回！
        if (user != null && user.getStatus() != null && user.getStatus() == 1) {
            return Result.error("您的账号已被封禁，无法登录系统！");
        }

        if (user == null || !user.getPassword().equals(loginDto.getPassword())) {
            return Result.error("账号或密码错误");
        }
        user.setPassword(null);
        return Result.success(user);
    }

    // 2. 注册
    @PostMapping("/register")
    public Result<SysUser> register(@RequestBody RegisterDto registerDto) {
        QueryWrapper<SysUser> wrapper = new QueryWrapper<>();
        wrapper.eq("username", registerDto.getUsername());
        if (userService.count(wrapper) > 0) return Result.error("用户名已存在");

        SysUser user = new SysUser();
        BeanUtils.copyProperties(registerDto, user);
        user.setRole("user");
        user.setStatus(0); // 确保新注册用户状态正常
        user.setCreateTime(LocalDateTime.now());
        userService.save(user);
        return Result.success(user);
    }

    // 3. 【核心】用户主页聚合接口 (包含作品、点赞、收藏)
    @GetMapping("/profile/{id}")
    public Result<Map<String, Object>> getUserProfile(@PathVariable Long id) {
        Map<String, Object> map = new HashMap<>();

        // 1. 用户信息
        SysUser user = userService.getById(id);
        if(user != null) user.setPassword(null);
        map.put("user", user);

        // 2. 统计数据
        map.put("followCount", followMapper.selectCount(new QueryWrapper<UserFollow>().eq("user_id", id)));
        map.put("fanCount", followMapper.selectCount(new QueryWrapper<UserFollow>().eq("follow_id", id)));

        // 3. 他的作品
        map.put("projects", projectService.list(new QueryWrapper<ProjectInfo>().eq("user_id", id).orderByDesc("create_time")));

        // 4. 他点赞的项目
        List<ProjectLike> likes = likeMapper.selectList(new QueryWrapper<ProjectLike>().eq("user_id", id));
        if (!likes.isEmpty()) {
            List<Long> likeIds = likes.stream().map(ProjectLike::getProjectId).collect(Collectors.toList());
            map.put("likedProjects", projectService.list(new QueryWrapper<ProjectInfo>().in("id", likeIds)));
        } else {
            map.put("likedProjects", new ArrayList<>());
        }

        // 5. 他收藏的项目
        List<ProjectFavorite> favs = favoriteMapper.selectList(new QueryWrapper<ProjectFavorite>().eq("user_id", id));
        if (!favs.isEmpty()) {
            List<Long> favIds = favs.stream().map(ProjectFavorite::getProjectId).collect(Collectors.toList());
            map.put("favoritedProjects", projectService.list(new QueryWrapper<ProjectInfo>().in("id", favIds)));
        } else {
            map.put("favoritedProjects", new ArrayList<>());
        }

        return Result.success(map);
    }

    // 4. 更新 & 密码
    @PostMapping("/update")
    public Result<SysUser> updateInfo(@RequestBody SysUser user) {
        boolean success = userService.updateById(user);
        if (success) {
            SysUser newUser = userService.getById(user.getId());
            newUser.setPassword(null);
            return Result.success(newUser);
        }
        return Result.error("更新失败");
    }

    @PostMapping("/password")
    public Result<String> updatePassword(@RequestParam Long userId, @RequestParam String oldPwd, @RequestParam String newPwd) {
        SysUser user = userService.getById(userId);
        if (user == null) return Result.error("用户不存在");
        if (!user.getPassword().equals(oldPwd)) return Result.error("原密码错误");
        user.setPassword(newPwd);
        userService.updateById(user);
        return Result.success("密码修改成功");
    }

    // 5. 管理员
    @GetMapping("/list")
    public Result<List<SysUser>> list() {
        return Result.success(userService.list());
    }

    @PostMapping("/updateRole")
    public Result<String> updateRole(@RequestBody SysUser user) {
        return userService.updateById(user) ? Result.success("权限修改成功") : Result.error("操作失败");
    }

    // 状态更新接口 (管理员封禁/解封使用)
    @PostMapping("/updateStatus")
    public Result<String> updateStatus(@RequestBody SysUser user) {
        return userService.updateById(user) ? Result.success("状态更新成功") : Result.error("操作失败");
    }
}