package com.xiaoyou.social.dto;

import lombok.Data;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String phone;
    private String email;
    private Integer role;
    private Integer status;
    private Integer isVerified;
}
