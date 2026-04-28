package com.xiaoyou.social.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class LocationDTO {
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String province;
    private String city;
    private String district;
    private String address;
}
