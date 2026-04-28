package com.xiaoyou.social.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyou.social.dto.LoginDTO;
import com.xiaoyou.social.dto.RegisterDTO;
import com.xiaoyou.social.dto.TokenVO;
import com.xiaoyou.social.dto.UserVO;
import com.xiaoyou.social.entity.User;

public interface UserService extends IService<User> {
    TokenVO login(LoginDTO loginDTO);
    UserVO register(RegisterDTO registerDTO);
    UserVO getCurrentUser();
    Long getCurrentUserId();
}
