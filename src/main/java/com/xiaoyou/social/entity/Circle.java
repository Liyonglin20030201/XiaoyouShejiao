package com.xiaoyou.social.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("circle")
public class Circle implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String avatar;

    private String coverImage;

    private String description;

    private String category;

    private Long ownerId;

    private Integer memberCount;

    private Integer postCount;

    private Integer isPrivate;

    private Integer needReview;

    private String announcement;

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
    private CircleMember myMemberInfo;

    @TableField(exist = false)
    private Boolean isJoined;
}
