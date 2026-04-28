package com.xiaoyou.social.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaoyou.social.common.Result;
import com.xiaoyou.social.entity.ChatGroup;
import com.xiaoyou.social.entity.GroupMember;
import com.xiaoyou.social.entity.GroupMessage;
import com.xiaoyou.social.service.ChatGroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/groups")
public class GroupController {

    @Autowired
    private ChatGroupService chatGroupService;

    @PostMapping("/create")
    public Result<ChatGroup> createGroup(@RequestParam String name,
                                          @RequestParam(required = false) String avatar,
                                          @RequestParam(required = false) String description,
                                          @RequestParam(required = false) List<Long> memberUserIds) {
        ChatGroup group = chatGroupService.createGroup(name, avatar, description, memberUserIds);
        return Result.success(group);
    }

    @PostMapping("/{groupId}/disband")
    public Result<Void> disbandGroup(@PathVariable Long groupId) {
        chatGroupService.disbandGroup(groupId);
        return Result.success();
    }

    @PutMapping("/{groupId}")
    public Result<ChatGroup> updateGroupInfo(@PathVariable Long groupId,
                                            @RequestParam(required = false) String name,
                                            @RequestParam(required = false) String avatar,
                                            @RequestParam(required = false) String description) {
        ChatGroup group = chatGroupService.updateGroupInfo(groupId, name, avatar, description);
        return Result.success(group);
    }

    @PostMapping("/{groupId}/members/add")
    public Result<Void> addMembers(@PathVariable Long groupId,
                                    @RequestBody List<Long> userIds) {
        chatGroupService.addMembers(groupId, userIds);
        return Result.success();
    }

    @PostMapping("/{groupId}/members/remove")
    public Result<Void> removeMember(@PathVariable Long groupId,
                                      @RequestParam Long userId) {
        chatGroupService.removeMember(groupId, userId);
        return Result.success();
    }

    @PostMapping("/{groupId}/members/role")
    public Result<Void> setMemberRole(@PathVariable Long groupId,
                                        @RequestParam Long userId,
                                        @RequestParam Integer role) {
        chatGroupService.setMemberRole(groupId, userId, role);
        return Result.success();
    }

    @PostMapping("/{groupId}/members/mute")
    public Result<Void> muteMember(@PathVariable Long groupId,
                                    @RequestParam Long userId,
                                    @RequestParam Integer minutes) {
        chatGroupService.muteMember(groupId, userId, minutes);
        return Result.success();
    }

    @PostMapping("/{groupId}/members/unmute")
    public Result<Void> unmuteMember(@PathVariable Long groupId,
                                      @RequestParam Long userId) {
        chatGroupService.unmuteMember(groupId, userId);
        return Result.success();
    }

    @GetMapping("/my")
    public Result<List<ChatGroup>> getMyGroups() {
        List<ChatGroup> groups = chatGroupService.getMyGroups();
        return Result.success(groups);
    }

    @GetMapping("/{groupId}/members")
    public Result<List<GroupMember>> getGroupMembers(@PathVariable Long groupId) {
        List<GroupMember> members = chatGroupService.getGroupMembers(groupId);
        return Result.success(members);
    }

    @GetMapping("/{groupId}")
    public Result<ChatGroup> getGroupDetail(@PathVariable Long groupId) {
        ChatGroup group = chatGroupService.getGroupDetail(groupId);
        return Result.success(group);
    }

    @PostMapping("/{groupId}/messages/send")
    public Result<GroupMessage> sendGroupMessage(@PathVariable Long groupId,
                                                    @RequestParam String content,
                                                    @RequestParam(required = false, defaultValue = "1") Integer msgType) {
        GroupMessage message = chatGroupService.sendGroupMessage(groupId, content, msgType);
        return Result.success(message);
    }

    @GetMapping("/{groupId}/messages")
    public Result<Page<GroupMessage>> getGroupMessages(@PathVariable Long groupId,
                                                         @RequestParam(defaultValue = "1") Integer page,
                                                         @RequestParam(defaultValue = "20") Integer size) {
        Page<GroupMessage> messages = chatGroupService.getGroupMessages(groupId, page, size);
        return Result.success(messages);
    }

    @PostMapping("/{groupId}/messages/read")
    public Result<Void> markGroupMessagesAsRead(@PathVariable Long groupId) {
        chatGroupService.markGroupMessagesAsRead(groupId);
        return Result.success();
    }

    @GetMapping("/unread-count")
    public Result<Integer> getTotalGroupUnreadCount() {
        Integer count = chatGroupService.getTotalGroupUnreadCount();
        return Result.success(count);
    }
}
