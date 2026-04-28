package com.xiaoyou.social.controller;

import com.xiaoyou.social.common.Result;
import com.xiaoyou.social.dto.LoginDTO;
import com.xiaoyou.social.dto.RegisterDTO;
import com.xiaoyou.social.dto.TokenVO;
import com.xiaoyou.social.dto.UserVO;
import com.xiaoyou.social.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<TokenVO> login(@Validated @RequestBody LoginDTO loginDTO) {
        TokenVO tokenVO = userService.login(loginDTO);
        return Result.success(tokenVO);
    }

    @PostMapping("/register")
    public Result<UserVO> register(@Validated @RequestBody RegisterDTO registerDTO) {
        UserVO userVO = userService.register(registerDTO);
        return Result.success(userVO);
    }

    @GetMapping("/current")
    public Result<UserVO> current() {
        UserVO userVO = userService.getCurrentUser();
        return Result.success(userVO);
    }
}
