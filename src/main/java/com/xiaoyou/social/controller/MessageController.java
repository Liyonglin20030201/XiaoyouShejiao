package com.xiaoyou.social.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaoyou.social.common.Result;
import com.xiaoyou.social.entity.ChatSession;
import com.xiaoyou.social.entity.PrivateMessage;
import com.xiaoyou.social.service.PrivateMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/messages")
public class MessageController {

    @Autowired
    private PrivateMessageService privateMessageService;

    @PostMapping("/send")
    public Result<PrivateMessage> sendMessage(@RequestParam Long toUserId,
                                               @RequestParam String content,
                                               @RequestParam(required = false, defaultValue = "1") Integer msgType) {
        PrivateMessage message = privateMessageService.sendMessage(toUserId, content, msgType);
        return Result.success(message);
    }

    @GetMapping("/history/{targetUserId}")
    public Result<Page<PrivateMessage>> getHistoryMessages(@PathVariable Long targetUserId,
                                                             @RequestParam(defaultValue = "1") Integer page,
                                                             @RequestParam(defaultValue = "20") Integer size) {
        Page<PrivateMessage> messages = privateMessageService.getHistoryMessages(targetUserId, page, size);
        return Result.success(messages);
    }

    @GetMapping("/sessions")
    public Result<List<ChatSession>> getChatSessions() {
        List<ChatSession> sessions = privateMessageService.getChatSessions();
        return Result.success(sessions);
    }

    @PostMapping("/read/{targetUserId}")
    public Result<Void> markAsRead(@PathVariable Long targetUserId) {
        privateMessageService.markAsRead(targetUserId);
        return Result.success();
    }

    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount() {
        Integer count = privateMessageService.getUnreadCount();
        return Result.success(count);
    }
}
