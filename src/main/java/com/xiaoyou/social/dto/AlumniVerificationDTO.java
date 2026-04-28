package com.xiaoyou.social.dto;

import lombok.Data;

@Data
public class AlumniVerificationDTO {
    private String realName;
    private String studentId;
    private Integer graduateYear;
    private String major;
    private String department;
    private String certificateImage;
}
