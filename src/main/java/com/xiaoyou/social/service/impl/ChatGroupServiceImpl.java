package com.xiaoyou.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyou.social.entity.ChatGroup;
import com.xiaoyou.social.entity.GroupMember;
import com.xiaoyou.social.entity.GroupMessage;
import com.xiaoyou.social.entity.GroupMessageRead;
import com.xiaoyou.social.entity.UserProfile;
import com.xiaoyou.social.mapper.ChatGroupMapper;
import com.xiaoyou.social.mapper.GroupMemberMapper;
import com.xiaoyou.social.mapper.GroupMessageMapper;
import com.xiaoyou.social.mapper.GroupMessageReadMapper;
import com.xiaoyou.social.mapper.UserProfileMapper;
import com.xiaoyou.social.service.ChatGroupService;
import com.xiaoyou.social.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ChatGroupServiceImpl extends ServiceImpl<ChatGroupMapper, ChatGroup> 
    implements ChatGroupService {

    @Autowired
    private UserService userService;

    @Autowired
    private GroupMemberMapper groupMemberMapper;

    @Autowired
    private GroupMessageMapper groupMessageMapper;

    @Autowired
    private GroupMessageReadMapper groupMessageReadMapper;

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatGroup createGroup(String name, String avatar, String description, List<Long> memberUserIds) {
        Long userId = userService.getCurrentUserId();
        
        if (name == null || name.trim().isEmpty()) {
            throw new RuntimeException("群组名称不能为空");
        }

        ChatGroup group = new ChatGroup();
        group.setName(name);
        group.setAvatar(avatar);
        group.setDescription(description);
        group.setOwnerId(userId);
        group.setMaxMembers(500);
        group.setMemberCount(1);
        group.setStatus(1);
        this.save(group);

        GroupMember ownerMember = new GroupMember();
        ownerMember.setGroupId(group.getId());
        ownerMember.setUserId(userId);
        ownerMember.setRole(1);
        groupMemberMapper.insert(ownerMember);

        if (memberUserIds != null && !memberUserIds.isEmpty()) {
            List<Long> uniqueIds = memberUserIds.stream()
                .filter(id -> !id.equals(userId))
                .distinct()
                .collect(Collectors.toList());
            
            for (Long memberId : uniqueIds) {
                GroupMember member = new GroupMember();
                member.setGroupId(group.getId());
                member.setUserId(memberId);
                member.setRole(3);
                groupMemberMapper.insert(member);
            }
            
            group.setMemberCount(group.getMemberCount() + uniqueIds.size());
            this.updateById(group);
        }

        return group;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disbandGroup(Long groupId) {
        Long userId = userService.getCurrentUserId();
        ChatGroup group = this.getById(groupId);
        
        if (group == null) {
            throw new RuntimeException("群组不存在");
        }
        if (!group.getOwnerId().equals(userId)) {
            throw new RuntimeException("只有群主可以解散群组");
        }

        group.setStatus(0);
        this.updateById(group);

        groupMemberMapper.delete(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getGroupId, groupId)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatGroup updateGroupInfo(Long groupId, String name, String avatar, String description) {
        Long userId = userService.getCurrentUserId();
        ChatGroup group = this.getById(groupId);
        
        if (group == null) {
            throw new RuntimeException("群组不存在");
        }

        GroupMember member = groupMemberMapper.selectOne(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getGroupId, groupId)
                .eq(GroupMember::getUserId, userId)
        );
        
        if (member == null || member.getRole() > 2) {
            throw new RuntimeException("无权限修改群组信息");
        }

        if (name != null) group.setName(name);
        if (avatar != null) group.setAvatar(avatar);
        if (description != null) group.setDescription(description);
        
        this.updateById(group);
        return group;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addMembers(Long groupId, List<Long> userIds) {
        Long userId = userService.getCurrentUserId();
        ChatGroup group = this.getById(groupId);
        
        if (group == null) {
            throw new RuntimeException("群组不存在");
        }

        GroupMember inviter = groupMemberMapper.selectOne(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getGroupId, groupId)
                .eq(GroupMember::getUserId, userId)
        );
        
        if (inviter == null) {
            throw new RuntimeException("您不是群成员");
        }

        List<GroupMember> existMembers = groupMemberMapper.selectList(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getGroupId, groupId)
        );
        
        Set<Long> existUserIds = existMembers.stream()
            .map(GroupMember::getUserId)
            .collect(Collectors.toSet());

        int addedCount = 0;
        for (Long addUserId : userIds) {
            if (!existUserIds.contains(addUserId)) {
                if (group.getMaxMembers() != null && 
                    existMembers.size() + addedCount >= group.getMaxMembers()) {
                    break;
                }
                
                GroupMember newMember = new GroupMember();
                newMember.setGroupId(groupId);
                newMember.setUserId(addUserId);
                newMember.setRole(3);
                groupMemberMapper.insert(newMember);
                addedCount++;
            }
        }

        if (addedCount > 0) {
            group.setMemberCount(group.getMemberCount() + addedCount);
            this.updateById(group);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMember(Long groupId, Long userId) {
        Long currentUserId = userService.getCurrentUserId();
        ChatGroup group = this.getById(groupId);
        
        if (group == null) {
            throw new RuntimeException("群组不存在");
        }

        GroupMember operator = groupMemberMapper.selectOne(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getGroupId, groupId)
                .eq(GroupMember::getUserId, currentUserId)
        );

        GroupMember targetMember = groupMemberMapper.selectOne(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getGroupId, groupId)
                .eq(GroupMember::getUserId, userId)
        );

        if (targetMember == null) {
            throw new RuntimeException("目标用户不是群成员");
        }

        if (operator == null) {
            throw new RuntimeException("您不是群成员");
        }

        if (currentUserId.equals(userId)) {
            if (group.getOwnerId().equals(userId)) {
                throw new RuntimeException("群主不能退出群聊，请先转让群主");
            }
        } else {
            if (operator.getRole() > 2) {
                throw new RuntimeException("只有群主和管理员可以移除成员");
            }
            if (targetMember.getRole() <= 2 && !operator.getRole().equals(1)) {
                throw new RuntimeException("只有群主可以移除管理员");
            }
        }

        groupMemberMapper.deleteById(targetMember.getId());
        
        group.setMemberCount(Math.max(0, group.getMemberCount() - 1));
        this.updateById(group);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setMemberRole(Long groupId, Long userId, Integer role) {
        Long currentUserId = userService.getCurrentUserId();
        ChatGroup group = this.getById(groupId);
        
        if (group == null) {
            throw new RuntimeException("群组不存在");
        }
        if (!group.getOwnerId().equals(currentUserId)) {
            throw new RuntimeException("只有群主可以设置管理员");
        }
        if (currentUserId.equals(userId)) {
            throw new RuntimeException("不能修改自己的角色");
        }
        if (role < 2 || role > 3) {
            throw new RuntimeException("无效的角色");
        }

        GroupMember member = groupMemberMapper.selectOne(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getGroupId, groupId)
                .eq(GroupMember::getUserId, userId)
        );
        
        if (member == null) {
            throw new RuntimeException("用户不是群成员");
        }

        member.setRole(role);
        groupMemberMapper.updateById(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void muteMember(Long groupId, Long userId, Integer minutes) {
        Long currentUserId = userService.getCurrentUserId();
        
        GroupMember operator = groupMemberMapper.selectOne(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getGroupId, groupId)
                .eq(GroupMember::getUserId, currentUserId)
        );
        
        if (operator == null || operator.getRole() > 2) {
            throw new RuntimeException("只有群主和管理员可以禁言");
        }

        GroupMember targetMember = groupMemberMapper.selectOne(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getGroupId, groupId)
                .eq(GroupMember::getUserId, userId)
        );
        
        if (targetMember == null) {
            throw new RuntimeException("用户不是群成员");
        }
        if (targetMember.getRole() <= 2) {
            throw new RuntimeException("不能禁言群主或管理员");
        }

        LocalDateTime muteUntil = LocalDateTime.now().plusMinutes(minutes);
        targetMember.setMuteUntil(muteUntil);
        groupMemberMapper.updateById(targetMember);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unmuteMember(Long groupId, Long userId) {
        Long currentUserId = userService.getCurrentUserId();
        
        GroupMember operator = groupMemberMapper.selectOne(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getGroupId, groupId)
                .eq(GroupMember::getUserId, currentUserId)
        );
        
        if (operator == null || operator.getRole() > 2) {
            throw new RuntimeException("只有群主和管理员可以解除禁言");
        }

        GroupMember targetMember = groupMemberMapper.selectOne(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getGroupId, groupId)
                .eq(GroupMember::getUserId, userId)
        );
        
        if (targetMember == null) {
            throw new RuntimeException("用户不是群成员");
        }

        targetMember.setMuteUntil(null);
        groupMemberMapper.updateById(targetMember);
    }

    @Override
    public List<ChatGroup> getMyGroups() {
        Long userId = userService.getCurrentUserId();
        
        List<GroupMember> myMembers = groupMemberMapper.selectList(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getUserId, userId)
        );
        
        if (myMembers.isEmpty()) {
            return List.of();
        }

        Set<Long> groupIds = myMembers.stream()
            .map(GroupMember::getGroupId)
            .collect(Collectors.toSet());

        List<ChatGroup> groups = this.list(
            Wrappers.<ChatGroup>lambdaQuery()
                .in(ChatGroup::getId, groupIds)
                .eq(ChatGroup::getStatus, 1)
                .orderByDesc(ChatGroup::getUpdatedAt)
        );

        Map<Long, GroupMember> memberMap = myMembers.stream()
            .collect(Collectors.toMap(GroupMember::getGroupId, m -> m));

        for (ChatGroup group : groups) {
            group.setMyMemberInfo(memberMap.get(group.getId()));
            
            GroupMessage lastMessage = groupMessageMapper.selectOne(
                Wrappers.<GroupMessage>lambdaQuery()
                    .eq(GroupMessage::getGroupId, group.getId())
                    .orderByDesc(GroupMessage::getCreatedAt)
                    .last("LIMIT 1")
            );
            group.setLastMessage(lastMessage);
            
            group.setUnreadCount(getGroupUnreadCount(group.getId()));
        }

        return groups;
    }

    @Override
    public List<GroupMember> getGroupMembers(Long groupId) {
        Long userId = userService.getCurrentUserId();
        
        GroupMember myMember = groupMemberMapper.selectOne(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getGroupId, groupId)
                .eq(GroupMember::getUserId, userId)
        );
        
        if (myMember == null) {
            throw new RuntimeException("您不是群成员");
        }

        List<GroupMember> members = groupMemberMapper.selectList(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getGroupId, groupId)
                .orderByAsc(GroupMember::getRole)
                .orderByAsc(GroupMember::getJoinedAt)
        );

        Set<Long> userIds = members.stream()
            .map(GroupMember::getUserId)
            .collect(Collectors.toSet());

        Map<Long, UserProfile> profileMap = userProfileMapper.selectList(
            Wrappers.<UserProfile>lambdaQuery()
                .in(UserProfile::getUserId, userIds)
        ).stream().collect(Collectors.toMap(UserProfile::getUserId, p -> p));

        for (GroupMember member : members) {
            member.setUserProfile(profileMap.get(member.getUserId()));
        }

        return members;
    }

    @Override
    public ChatGroup getGroupDetail(Long groupId) {
        Long userId = userService.getCurrentUserId();
        
        ChatGroup group = this.getById(groupId);
        if (group == null) {
            throw new RuntimeException("群组不存在");
        }

        GroupMember myMember = groupMemberMapper.selectOne(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getGroupId, groupId)
                .eq(GroupMember::getUserId, userId)
        );
        
        if (myMember == null) {
            throw new RuntimeException("您不是群成员");
        }

        group.setMyMemberInfo(myMember);
        group.setUnreadCount(getGroupUnreadCount(groupId));

        UserProfile ownerProfile = userProfileMapper.selectOne(
            Wrappers.<UserProfile>lambdaQuery()
                .eq(UserProfile::getUserId, group.getOwnerId())
        );
        group.setOwnerProfile(ownerProfile);

        return group;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GroupMessage sendGroupMessage(Long groupId, String content, Integer msgType) {
        Long userId = userService.getCurrentUserId();
        
        GroupMember member = groupMemberMapper.selectOne(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getGroupId, groupId)
                .eq(GroupMember::getUserId, userId)
        );
        
        if (member == null) {
            throw new RuntimeException("您不是群成员");
        }

        if (member.getMuteUntil() != null && member.getMuteUntil().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("您已被禁言");
        }

        GroupMessage message = new GroupMessage();
        message.setGroupId(groupId);
        message.setFromUserId(userId);
        message.setContent(content);
        message.setMsgType(msgType != null ? msgType : 1);
        groupMessageMapper.insert(message);

        ChatGroup group = this.getById(groupId);
        group.setUpdatedAt(LocalDateTime.now());
        this.updateById(group);

        UserProfile fromProfile = userProfileMapper.selectOne(
            Wrappers.<UserProfile>lambdaQuery()
                .eq(UserProfile::getUserId, userId)
        );
        message.setFromUserProfile(fromProfile);

        return message;
    }

    @Override
    public Page<GroupMessage> getGroupMessages(Long groupId, Integer page, Integer size) {
        Long userId = userService.getCurrentUserId();
        
        GroupMember member = groupMemberMapper.selectOne(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getGroupId, groupId)
                .eq(GroupMember::getUserId, userId)
        );
        
        if (member == null) {
            throw new RuntimeException("您不是群成员");
        }

        Page<GroupMessage> messagePage = groupMessageMapper.selectPage(
            new Page<>(page, size),
            Wrappers.<GroupMessage>lambdaQuery()
                .eq(GroupMessage::getGroupId, groupId)
                .orderByDesc(GroupMessage::getCreatedAt)
        );

        List<GroupMessage> messages = messagePage.getRecords();
        if (!messages.isEmpty()) {
            Set<Long> userIds = messages.stream()
                .map(GroupMessage::getFromUserId)
                .collect(Collectors.toSet());

            Map<Long, UserProfile> profileMap = userProfileMapper.selectList(
                Wrappers.<UserProfile>lambdaQuery()
                    .in(UserProfile::getUserId, userIds)
            ).stream().collect(Collectors.toMap(UserProfile::getUserId, p -> p));

            Set<Long> messageIds = messages.stream()
                .map(GroupMessage::getId)
                .collect(Collectors.toSet());

            Set<Long> readMessageIds = groupMessageReadMapper.selectList(
                Wrappers.<GroupMessageRead>lambdaQuery()
                    .eq(GroupMessageRead::getGroupId, groupId)
                    .eq(GroupMessageRead::getUserId, userId)
                    .in(GroupMessageRead::getMessageId, messageIds)
            ).stream().map(GroupMessageRead::getMessageId).collect(Collectors.toSet());

            for (GroupMessage message : messages) {
                message.setFromUserProfile(profileMap.get(message.getFromUserId()));
                message.setIsRead(readMessageIds.contains(message.getId()));
            }
        }

        return messagePage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markGroupMessagesAsRead(Long groupId) {
        Long userId = userService.getCurrentUserId();
        
        List<GroupMessage> unreadMessages = groupMessageMapper.selectList(
            Wrappers.<GroupMessage>lambdaQuery()
                .eq(GroupMessage::getGroupId, groupId)
                .notInSql(GroupMessage::getId, 
                    "SELECT message_id FROM group_message_read WHERE group_id = " + groupId + " AND user_id = " + userId)
        );

        for (GroupMessage message : unreadMessages) {
            GroupMessageRead read = new GroupMessageRead();
            read.setMessageId(message.getId());
            read.setGroupId(groupId);
            read.setUserId(userId);
            groupMessageReadMapper.insert(read);
        }
    }

    @Override
    public Integer getGroupUnreadCount(Long groupId) {
        Long userId = userService.getCurrentUserId();
        
        Long totalCount = groupMessageMapper.selectCount(
            Wrappers.<GroupMessage>lambdaQuery()
                .eq(GroupMessage::getGroupId, groupId)
        );

        Long readCount = groupMessageReadMapper.selectCount(
            Wrappers.<GroupMessageRead>lambdaQuery()
                .eq(GroupMessageRead::getGroupId, groupId)
                .eq(GroupMessageRead::getUserId, userId)
        );

        return Math.toIntExact(totalCount - readCount);
    }

    @Override
    public Integer getTotalGroupUnreadCount() {
        Long userId = userService.getCurrentUserId();
        
        List<GroupMember> myMembers = groupMemberMapper.selectList(
            Wrappers.<GroupMember>lambdaQuery()
                .eq(GroupMember::getUserId, userId)
        );
        
        if (myMembers.isEmpty()) {
            return 0;
        }

        int totalUnread = 0;
        for (GroupMember member : myMembers) {
            totalUnread += getGroupUnreadCount(member.getGroupId());
        }
        
        return totalUnread;
    }
}
