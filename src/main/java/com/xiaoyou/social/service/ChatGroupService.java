package com.xiaoyou.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyou.social.entity.ChatGroup;
import com.xiaoyou.social.entity.GroupMember;
import com.xiaoyou.social.entity.GroupMessage;

import java.util.List;

public interface ChatGroupService extends IService<ChatGroup> {
    ChatGroup createGroup(String name, String avatar, String description, List<Long> memberUserIds);
    void disbandGroup(Long groupId);
    ChatGroup updateGroupInfo(Long groupId, String name, String avatar, String description);
    
    void addMembers(Long groupId, List<Long> userIds);
    void removeMember(Long groupId, Long userId);
    void setMemberRole(Long groupId, Long userId, Integer role);
    void muteMember(Long groupId, Long userId, Integer minutes);
    void unmuteMember(Long groupId, Long userId);
    
    List<ChatGroup> getMyGroups();
    List<GroupMember> getGroupMembers(Long groupId);
    ChatGroup getGroupDetail(Long groupId);
    
    GroupMessage sendGroupMessage(Long groupId, String content, Integer msgType);
    Page<GroupMessage> getGroupMessages(Long groupId, Integer page, Integer size);
    void markGroupMessagesAsRead(Long groupId);
    Integer getGroupUnreadCount(Long groupId);
    Integer getTotalGroupUnreadCount();
}
