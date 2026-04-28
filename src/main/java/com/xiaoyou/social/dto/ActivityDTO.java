package com.xiaoyou.social.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ActivityDTO {
    private String title;
    private String content;
    private String coverImage;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String locationName;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Integer maxParticipants;
    private LocalDateTime registrationDeadline;
}
