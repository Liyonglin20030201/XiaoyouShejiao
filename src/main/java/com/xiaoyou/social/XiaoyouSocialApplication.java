package com.xiaoyou.social;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.xiaoyou.social.mapper")
public class XiaoyouSocialApplication {
    public static void main(String[] args) {
        SpringApplication.run(XiaoyouSocialApplication.class, args);
    }
}
