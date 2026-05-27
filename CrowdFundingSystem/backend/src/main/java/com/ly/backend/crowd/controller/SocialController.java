package com.ly.backend.crowd.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ly.backend.crowd.common.Result;
import com.ly.backend.crowd.dto.ShareDTO; // 新增 DTO 导入
import com.ly.backend.crowd.entity.FriendRequest;
import com.ly.backend.crowd.entity.SysUser;
import com.ly.backend.crowd.entity.UserFollow;
import com.ly.backend.crowd.entity.UserMessage;
import com.ly.backend.crowd.mapper.FriendRequestMapper;
import com.ly.backend.crowd.mapper.SysUserMapper;
import com.ly.backend.crowd.mapper.UserFollowMapper;
import com.ly.backend.crowd.mapper.UserMessageMapper;
import com.ly.backend.crowd.service.IUserMessageService; // 新增 Service 导入
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/social")
public class SocialController {

    @Autowired private UserFollowMapper followMapper;
    @Autowired private UserMessageMapper messageMapper;
    @Autowired private SysUserMapper userMapper;
    @Autowired private FriendRequestMapper requestMapper;

    // 注入我们新写的 MessageService，用于批量插入分享消息
    @Autowired private IUserMessageService messageService;

    // ================== 核心功能：聊天 ==================

    /**
     * 发送私信 (增加限制：若不是互关，只能发一条)
     */
    @PostMapping("/msg/send")
    public Result<String> sendMsg(@RequestBody UserMessage msg) {
        // 1. 检查是否互相关注
        boolean isMutual = checkMutual(msg.getSenderId(), msg.getReceiverId());

        if (!isMutual) {
            // 2. 如果不是互关，检查是否已经发送过消息给这个人
            QueryWrapper<UserMessage> qw = new QueryWrapper<>();
            qw.eq("sender_id", msg.getSenderId())
                    .eq("receiver_id", msg.getReceiverId());

            Long count = messageMapper.selectCount(qw);
            if (count > 0) {
                return Result.error("对方未关注你，只能发送一条验证消息");
            }
        }

        // 注意：如果是普通聊天，默认 messageType 为 0 或 null，不会影响正常的聊天记录
        msg.setCreateTime(LocalDateTime.now());
        messageMapper.insert(msg);
        return Result.success("发送成功");
    }

    /**
     * 辅助方法：检查两人是否互相关注
     */
    private boolean checkMutual(Long userA, Long userB) {
        // 检查 A -> B
        Long count1 = followMapper.selectCount(new QueryWrapper<UserFollow>()
                .eq("user_id", userA).eq("follow_id", userB));
        // 检查 B -> A
        Long count2 = followMapper.selectCount(new QueryWrapper<UserFollow>()
                .eq("user_id", userB).eq("follow_id", userA));

        return count1 > 0 && count2 > 0;
    }

    @GetMapping("/msg/history")
    public Result<List<UserMessage>> getHistory(@RequestParam Long userId, @RequestParam Long friendId) {
        QueryWrapper<UserMessage> qw = new QueryWrapper<>();
        qw.and(wrapper -> wrapper
                .nested(i -> i.eq("sender_id", userId).eq("receiver_id", friendId))
                .or()
                .nested(i -> i.eq("sender_id", friendId).eq("receiver_id", userId))
        );
        qw.orderByAsc("create_time");
        return Result.success(messageMapper.selectList(qw));
    }

    // ================== 1. 好友申请模块 ==================

    @PostMapping("/request/send")
    public Result<String> sendRequest(@RequestBody FriendRequest req) {
        if (req.getSenderId().equals(req.getReceiverId())) return Result.error("不能添加自己");

        // 检查是否已关注
        QueryWrapper<UserFollow> qw = new QueryWrapper<>();
        qw.eq("user_id", req.getSenderId()).eq("follow_id", req.getReceiverId());
        if (followMapper.selectCount(qw) > 0) return Result.error("已关注了");

        // 检查重复申请
        QueryWrapper<FriendRequest> qwReq = new QueryWrapper<>();
        qwReq.eq("sender_id", req.getSenderId()).eq("receiver_id", req.getReceiverId()).eq("status", 0);
        if (requestMapper.selectCount(qwReq) > 0) return Result.error("申请已发送");

        req.setStatus(0);
        req.setCreateTime(LocalDateTime.now());
        requestMapper.insert(req);
        return Result.success("申请已发送");
    }

    @GetMapping("/request/my")
    public Result<List<FriendRequest>> getMyRequests(@RequestParam Long userId) {
        QueryWrapper<FriendRequest> qw = new QueryWrapper<>();
        qw.eq("receiver_id", userId).eq("status", 0);
        qw.orderByDesc("create_time");
        List<FriendRequest> list = requestMapper.selectList(qw);
        for (FriendRequest req : list) {
            SysUser sender = userMapper.selectById(req.getSenderId());
            if (sender != null) req.setSenderName(sender.getUsername());
        }
        return Result.success(list);
    }

    @PostMapping("/request/accept")
    public Result<String> acceptRequest(@RequestParam Long requestId) {
        FriendRequest req = requestMapper.selectById(requestId);
        if (req == null) return Result.error("申请不存在");

        req.setStatus(1);
        requestMapper.updateById(req);

        // 自动互关
        saveFollowIfNotExists(req.getSenderId(), req.getReceiverId());
        saveFollowIfNotExists(req.getReceiverId(), req.getSenderId());
        return Result.success("已添加好友");
    }

    private void saveFollowIfNotExists(Long userId, Long followId) {
        QueryWrapper<UserFollow> qw = new QueryWrapper<>();
        qw.eq("user_id", userId).eq("follow_id", followId);
        if (followMapper.selectCount(qw) == 0) {
            UserFollow uf = new UserFollow();
            uf.setUserId(userId);
            uf.setFollowId(followId);
            uf.setCreateTime(LocalDateTime.now());
            followMapper.insert(uf);
        }
    }

    // ================== 2. 关注/粉丝列表 ==================

    @GetMapping("/follows")
    public Result<List<SysUser>> getMyFollows(@RequestParam Long userId) {
        QueryWrapper<UserFollow> qw = new QueryWrapper<>();
        qw.eq("user_id", userId);
        List<UserFollow> list = followMapper.selectList(qw);
        if (list.isEmpty()) return Result.success(new ArrayList<>());

        List<Long> ids = list.stream().map(UserFollow::getFollowId).collect(Collectors.toList());
        List<SysUser> users = userMapper.selectBatchIds(ids);
        if(users != null) users.forEach(u -> u.setPassword(null));
        return Result.success(users);
    }

    @GetMapping("/fans")
    public Result<List<SysUser>> getMyFans(@RequestParam Long userId) {
        QueryWrapper<UserFollow> qw = new QueryWrapper<>();
        qw.eq("follow_id", userId);
        List<UserFollow> list = followMapper.selectList(qw);
        if (list.isEmpty()) return Result.success(new ArrayList<>());

        List<Long> ids = list.stream().map(UserFollow::getUserId).collect(Collectors.toList());
        List<SysUser> users = userMapper.selectBatchIds(ids);
        if(users != null) users.forEach(u -> u.setPassword(null));
        return Result.success(users);
    }

    // ================== 3. 基础操作 ==================

    @GetMapping("/search/mobile")
    public Result<SysUser> searchByMobile(@RequestParam String mobile) {
        QueryWrapper<SysUser> qw = new QueryWrapper<>();
        qw.eq("phone", mobile);
        SysUser user = userMapper.selectOne(qw);
        if (user == null) return Result.error("未找到该用户");
        user.setPassword(null);
        return Result.success(user);
    }

    @PostMapping("/follow")
    public Result<String> follow(@RequestBody UserFollow follow) {
        QueryWrapper<UserFollow> qw = new QueryWrapper<>();
        qw.eq("user_id", follow.getUserId()).eq("follow_id", follow.getFollowId());
        if (followMapper.delete(qw) > 0) {
            return Result.success("已取消关注");
        } else {
            follow.setCreateTime(LocalDateTime.now());
            followMapper.insert(follow);
            return Result.success("关注成功");
        }
    }

    // 兼容旧接口
    @GetMapping("/friends")
    public Result<List<SysUser>> getFriends(@RequestParam Long userId) {
        return getMyFollows(userId);
    }

    // ================== 4. 分享功能模块 ==================

    /**
     * 批量分享项目给好友
     */
    @PostMapping("/share")
    public Result<String> shareProject(@RequestBody ShareDTO shareDTO) {
        if (shareDTO.getReceiverIds() == null || shareDTO.getReceiverIds().isEmpty()) {
            return Result.error("请至少选择一个好友进行分享");
        }

        List<UserMessage> messages = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        // 遍历选中的好友，为每个人生成一条分享消息
        for (Long receiverId : shareDTO.getReceiverIds()) {
            UserMessage msg = new UserMessage();
            msg.setSenderId(shareDTO.getSenderId());
            msg.setReceiverId(receiverId);
            msg.setContent(shareDTO.getContent()); // 例如："快来看看这个项目！"

            // 设置分享专用的字段
            msg.setMessageType(1); // 1 代表这是项目分享消息
            msg.setProjectId(shareDTO.getProjectId());
            msg.setCreateTime(now);

            messages.add(msg);
        }

        // 批量保存
        boolean success = messageService.saveBatch(messages);

        if (success) {
            return Result.success("成功分享给 " + messages.size() + " 位好友");
        } else {
            return Result.error("分享失败，请稍后重试");
        }
    }
}