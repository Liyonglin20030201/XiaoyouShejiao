package com.xiaoyou.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyou.social.entity.ChatSession;
import com.xiaoyou.social.entity.PrivateMessage;
import com.xiaoyou.social.entity.UserProfile;
import com.xiaoyou.social.mapper.ChatSessionMapper;
import com.xiaoyou.social.mapper.PrivateMessageMapper;
import com.xiaoyou.social.mapper.UserProfileMapper;
import com.xiaoyou.social.service.PrivateMessageService;
import com.xiaoyou.social.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PrivateMessageServiceImpl extends ServiceImpl<PrivateMessageMapper, PrivateMessage> 
    implements PrivateMessageService {

    @Autowired
    private UserService userService;

    @Autowired
    private ChatSessionMapper chatSessionMapper;

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PrivateMessage sendMessage(Long toUserId, String content, Integer msgType) {
        Long fromUserId = userService.getCurrentUserId();
        
        if (fromUserId.equals(toUserId)) {
            throw new RuntimeException("不能给自己发送消息");
        }

        PrivateMessage message = new PrivateMessage();
        message.setFromUserId(fromUserId);
        message.setToUserId(toUserId);
        message.setContent(content);
        message.setMsgType(msgType != null ? msgType : 1);
        message.setIsRead(0);
        this.save(message);

        updateChatSession(fromUserId, toUserId, content, message.getCreatedAt());
        updateChatSession(toUserId, fromUserId, content, message.getCreatedAt(), 1);

        return message;
    }

    @Override
    public Page<PrivateMessage> getHistoryMessages(Long targetUserId, Integer page, Integer size) {
        Long currentUserId = userService.getCurrentUserId();
        
        Page<PrivateMessage> messagePage = this.page(
            new Page<>(page, size),
            Wrappers.<PrivateMessage>lambdaQuery()
                .and(w -> w
                    .eq(PrivateMessage::getFromUserId, currentUserId)
                    .eq(PrivateMessage::getToUserId, targetUserId)
                )
                .or(w -> w
                    .eq(PrivateMessage::getFromUserId, targetUserId)
                    .eq(PrivateMessage::getToUserId, currentUserId)
                )
                .orderByDesc(PrivateMessage::getCreatedAt)
        );
        
        enrichMessages(messagePage.getRecords());
        return messagePage;
    }

    @Override
    public List<ChatSession> getChatSessions() {
        Long currentUserId = userService.getCurrentUserId();
        
        List<ChatSession> sessions = chatSessionMapper.selectList(
            Wrappers.<ChatSession>lambdaQuery()
                .eq(ChatSession::getUserId, currentUserId)
                .orderByDesc(ChatSession::getLastMessageTime)
        );
        
        enrichSessions(sessions);
        return sessions;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long targetUserId) {
        Long currentUserId = userService.getCurrentUserId();
        
        this.update(
            Wrappers.<PrivateMessage>lambdaUpdate()
                .eq(PrivateMessage::getFromUserId, targetUserId)
                .eq(PrivateMessage::getToUserId, currentUserId)
                .eq(PrivateMessage::getIsRead, 0)
                .set(PrivateMessage::getIsRead, 1)
        );

        chatSessionMapper.update(
            Wrappers.<ChatSession>lambdaUpdate()
                .eq(ChatSession::getUserId, currentUserId)
                .eq(ChatSession::getTargetUserId, targetUserId)
                .set(ChatSession::getUnreadCount, 0)
        );
    }

    @Override
    public Integer getUnreadCount() {
        Long currentUserId = userService.getCurrentUserId();
        
        return chatSessionMapper.selectList(
            Wrappers.<ChatSession>lambdaQuery()
                .eq(ChatSession::getUserId, currentUserId)
        ).stream().mapToInt(ChatSession::getUnreadCount).sum();
    }

    private void updateChatSession(Long userId, Long targetUserId, String lastMessage, LocalDateTime lastMessageTime) {
        updateChatSession(userId, targetUserId, lastMessage, lastMessageTime, 0);
    }

    private void updateChatSession(Long userId, Long targetUserId, String lastMessage, 
                                    LocalDateTime lastMessageTime, Integer unreadIncrement) {
        ChatSession session = chatSessionMapper.selectOne(
            Wrappers.<ChatSession>lambdaQuery()
                .eq(ChatSession::getUserId, userId)
                .eq(ChatSession::getTargetUserId, targetUserId)
        );

        if (session != null) {
            session.setLastMessage(lastMessage);
            session.setLastMessageTime(lastMessageTime);
            session.setUnreadCount(session.getUnreadCount() + unreadIncrement);
            chatSessionMapper.updateById(session);
        } else {
            session = new ChatSession();
            session.setUserId(userId);
            session.setTargetUserId(targetUserId);
            session.setLastMessage(lastMessage);
            session.setLastMessageTime(lastMessageTime);
            session.setUnreadCount(unreadIncrement);
            chatSessionMapper.insert(session);
        }
    }

    private void enrichMessages(List<PrivateMessage> messages) {
        if (messages.isEmpty()) {
            return;
        }
        
        Set<Long> fromUserIds = messages.stream().map(PrivateMessage::getFromUserId).collect(Collectors.toSet());

        Map<Long, UserProfile> profileMap = userProfileMapper.selectList(
            Wrappers.<UserProfile>lambdaQuery()
                .in(UserProfile::getUserId, fromUserIds)
        ).stream().collect(Collectors.toMap(UserProfile::getUserId, p -> p));

        for (PrivateMessage message : messages) {
            message.setFromUserProfile(profileMap.get(message.getFromUserId()));
        }
    }

    private void enrichSessions(List<ChatSession> sessions) {
        if (sessions.isEmpty()) {
            return;
        }
        
        Set<Long> targetUserIds = sessions.stream().map(ChatSession::getTargetUserId).collect(Collectors.toSet());

        Map<Long, UserProfile> profileMap = userProfileMapper.selectList(
            Wrappers.<UserProfile>lambdaQuery()
                .in(UserProfile::getUserId, targetUserIds)
        ).stream().collect(Collectors.toMap(UserProfile::getUserId, p -> p));

        for (ChatSession session : sessions) {
            session.setTargetUserProfile(profileMap.get(session.getTargetUserId()));
        }
    }
}
