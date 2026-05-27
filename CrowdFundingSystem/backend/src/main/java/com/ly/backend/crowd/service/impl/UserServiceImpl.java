package com.ly.backend.crowd.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ly.backend.crowd.entity.SysUser;
import com.ly.backend.crowd.mapper.SysUserMapper;
import com.ly.backend.crowd.service.IUserService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements IUserService {

    @Override
    public SysUser login(String username, String password) {
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        queryWrapper.eq("password", password);

        SysUser user = this.getOne(queryWrapper);
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        return user;
    }

    @Override
    public void register(SysUser user) {
        // 1. 检查用户名是否存在
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", user.getUsername());
        if (this.count(queryWrapper) > 0) {
            throw new RuntimeException("用户名已存在");
        }

        // 2. 补全默认信息
        // 【关键修改】判断 role 是否为空，如果为空，设置为字符串 "user"
        // 使用 StrUtil.isBlank 可以同时防 null 和防空字符串 ""
        if (StrUtil.isBlank(user.getRole())) {
            user.setRole("user"); // 以前是 setRole(0), 现在必须是字符串
        }

        // 设置创建时间
        user.setCreateTime(LocalDateTime.now());

        // 3. 保存到数据库
        this.save(user);
    }
}