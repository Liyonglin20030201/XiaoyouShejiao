package com.xiaoyou.social.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("circle_member")
public class CircleMember implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long circleId;

    private Long userId;

    private Integer role;

    private Integer status;

    private Long inviterId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime joinedAt;

    @TableField(exist = false)
    private UserProfile userProfile;

    @TableField(exist = false)
    private UserProfile inviterProfile;
}
