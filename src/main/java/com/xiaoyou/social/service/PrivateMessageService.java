package com.xiaoyou.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyou.social.entity.ChatSession;
import com.xiaoyou.social.entity.PrivateMessage;

import java.util.List;

public interface PrivateMessageService extends IService<PrivateMessage> {
    PrivateMessage sendMessage(Long toUserId, String content, Integer msgType);
    Page<PrivateMessage> getHistoryMessages(Long targetUserId, Integer page, Integer size);
    List<ChatSession> getChatSessions();
    void markAsRead(Long targetUserId);
    Integer getUnreadCount();
}
