package com.ly.backend.crowd.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ly.backend.crowd.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    // 只要继承 BaseMapper，就自动拥有了 selectById, insert, update 等几十个方法
    // 除非有非常复杂的 SQL，否则这里什么都不用写
}