package com.ly.backend.crowd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ly.backend.crowd.entity.SysUser;

public interface IUserService extends IService<SysUser> {
    // 这里定义一个专门的登录业务方法
    SysUser login(String username, String password);

    // 定义注册方法
    void register(SysUser user);
}