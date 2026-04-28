package com.xiaoyou.social.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyou.social.dto.LoginDTO;
import com.xiaoyou.social.dto.RegisterDTO;
import com.xiaoyou.social.dto.TokenVO;
import com.xiaoyou.social.dto.UserVO;
import com.xiaoyou.social.entity.PrivacySetting;
import com.xiaoyou.social.entity.User;
import com.xiaoyou.social.entity.UserProfile;
import com.xiaoyou.social.mapper.PrivacySettingMapper;
import com.xiaoyou.social.mapper.UserMapper;
import com.xiaoyou.social.mapper.UserProfileMapper;
import com.xiaoyou.social.security.util.JwtTokenUtil;
import com.xiaoyou.social.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Autowired
    private PrivacySettingMapper privacySettingMapper;

    @Override
    public TokenVO login(LoginDTO loginDTO) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtTokenUtil.generateToken(userDetails);

        User user = this.getOne(Wrappers.<User>lambdaQuery().eq(User::getUsername, userDetails.getUsername()));
        
        TokenVO tokenVO = new TokenVO();
        tokenVO.setToken(token);
        tokenVO.setUser(BeanUtil.copyProperties(user, UserVO.class));
        
        return tokenVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO register(RegisterDTO registerDTO) {
        User existUser = this.getOne(
            Wrappers.<User>lambdaQuery()
                .eq(User::getUsername, registerDTO.getUsername())
                .or()
                .eq(User::getPhone, registerDTO.getPhone())
        );
        if (existUser != null) {
            throw new RuntimeException("用户名或手机号已存在");
        }

        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        user.setRole(1);
        user.setStatus(1);
        user.setIsVerified(0);
        this.save(user);

        UserProfile userProfile = new UserProfile();
        userProfile.setUserId(user.getId());
        userProfileMapper.insert(userProfile);

        PrivacySetting privacySetting = new PrivacySetting();
        privacySetting.setUserId(user.getId());
        privacySetting.setShowRealName(1);
        privacySetting.setShowPhone(0);
        privacySetting.setShowEmail(0);
        privacySetting.setShowCompany(1);
        privacySetting.setAllowLocationSearch(1);
        privacySetting.setAllowPrivateMessage(1);
        privacySettingMapper.insert(privacySetting);

        return BeanUtil.copyProperties(user, UserVO.class);
    }

    @Override
    public UserVO getCurrentUser() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return null;
        }
        User user = this.getById(userId);
        return BeanUtil.copyProperties(user, UserVO.class);
    }

    @Override
    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails) {
            String username = ((UserDetails) principal).getUsername();
            User user = this.getOne(Wrappers.<User>lambdaQuery().eq(User::getUsername, username));
            return user != null ? user.getId() : null;
        }
        return null;
    }
}
