package com.ly.backend.crowd.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ly.backend.crowd.entity.UserMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMessageMapper extends BaseMapper<UserMessage> {
}