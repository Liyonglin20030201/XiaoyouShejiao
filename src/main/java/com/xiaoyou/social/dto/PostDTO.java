package com.xiaoyou.social.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PostDTO {
    private String content;
    private String images;
    private String locationName;
    private BigDecimal longitude;
    private BigDecimal latitude;
}
