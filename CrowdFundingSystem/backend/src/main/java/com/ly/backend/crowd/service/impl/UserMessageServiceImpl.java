package com.ly.backend.crowd.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ly.backend.crowd.entity.UserMessage;
import com.ly.backend.crowd.mapper.UserMessageMapper;
import com.ly.backend.crowd.service.IUserMessageService;
import org.springframework.stereotype.Service;

@Service
public class UserMessageServiceImpl extends ServiceImpl<UserMessageMapper, UserMessage> implements IUserMessageService {
}