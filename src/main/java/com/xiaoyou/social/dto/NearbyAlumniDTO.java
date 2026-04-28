package com.xiaoyou.social.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class NearbyAlumniDTO {
    private Long userId;
    private String realName;
    private String username;
    private String avatar;
    private String major;
    private String department;
    private Integer graduateYear;
    private String company;
    private String position;
    private String currentCity;
    private String bio;
    private Integer isVerified;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Double distance;
}
