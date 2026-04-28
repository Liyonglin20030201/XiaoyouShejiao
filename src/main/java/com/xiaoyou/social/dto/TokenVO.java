package com.xiaoyou.social.dto;

import lombok.Data;

@Data
public class TokenVO {
    private String token;
    private UserVO user;
}
