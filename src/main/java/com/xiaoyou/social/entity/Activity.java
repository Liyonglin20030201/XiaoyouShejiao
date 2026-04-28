package com.xiaoyou.social.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("activity")
public class Activity implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String title;

    private String content;

    private String coverImage;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String locationName;

    private java.math.BigDecimal longitude;

    private java.math.BigDecimal latitude;

    private Integer maxParticipants;

    private Integer currentParticipants;

    private LocalDateTime registrationDeadline;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private UserProfile userProfile;

    @TableField(exist = false)
    private Boolean isRegistered;
}
