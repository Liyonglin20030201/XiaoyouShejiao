package com.xiaoyou.social.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("job_post")
public class JobPost implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String companyName;

    private String positionName;

    private String location;

    private Integer salaryMin;

    private Integer salaryMax;

    private String salaryUnit;

    private String experienceRequired;

    private String educationRequired;

    private String jobDescription;

    private String requirements;

    private String contactName;

    private String contactPhone;

    private String contactEmail;

    private Integer viewCount;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private UserProfile userProfile;
}
