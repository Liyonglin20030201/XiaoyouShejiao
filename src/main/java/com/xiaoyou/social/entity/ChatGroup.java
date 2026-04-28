package com.xiaoyou.social.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("chat_group")
public class ChatGroup implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String avatar;

    private String description;

    private Long ownerId;

    private Integer maxMembers;

    private Integer memberCount;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private UserProfile ownerProfile;

    @TableField(exist = false)
    private GroupMember myMemberInfo;

    @TableField(exist = false)
    private GroupMessage lastMessage;

    @TableField(exist = false)
    private Integer unreadCount;
}
