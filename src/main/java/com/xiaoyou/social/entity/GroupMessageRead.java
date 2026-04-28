package com.xiaoyou.social.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("group_message_read")
public class GroupMessageRead implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long messageId;

    private Long groupId;

    private Long userId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime readAt;
}
