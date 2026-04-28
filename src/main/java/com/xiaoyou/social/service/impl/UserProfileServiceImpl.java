package com.xiaoyou.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyou.social.entity.PrivacySetting;
import com.xiaoyou.social.entity.UserProfile;
import com.xiaoyou.social.mapper.PrivacySettingMapper;
import com.xiaoyou.social.mapper.UserProfileMapper;
import com.xiaoyou.social.service.UserProfileService;
import com.xiaoyou.social.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserProfileServiceImpl extends ServiceImpl<UserProfileMapper, UserProfile> 
    implements UserProfileService {

    @Autowired
    private UserService userService;

    @Autowired
    private PrivacySettingMapper privacySettingMapper;

    @Override
    public UserProfile getMyProfile() {
        Long userId = userService.getCurrentUserId();
        return this.getOne(
            Wrappers.<UserProfile>lambdaQuery()
                .eq(UserProfile::getUserId, userId)
        );
    }

    @Override
    public UserProfile updateMyProfile(UserProfile profile) {
        Long userId = userService.getCurrentUserId();
        UserProfile exist = this.getOne(
            Wrappers.<UserProfile>lambdaQuery()
                .eq(UserProfile::getUserId, userId)
        );
        
        if (exist != null) {
            exist.setRealName(profile.getRealName());
            exist.setAvatar(profile.getAvatar());
            exist.setGender(profile.getGender());
            exist.setBirthday(profile.getBirthday());
            exist.setGraduateYear(profile.getGraduateYear());
            exist.setMajor(profile.getMajor());
            exist.setDepartment(profile.getDepartment());
            exist.setStudentId(profile.getStudentId());
            exist.setCurrentCity(profile.getCurrentCity());
            exist.setCompany(profile.getCompany());
            exist.setPosition(profile.getPosition());
            exist.setBio(profile.getBio());
            this.updateById(exist);
            return exist;
        }
        
        profile.setUserId(userId);
        this.save(profile);
        return profile;
    }

    @Override
    public UserProfile getProfileById(Long userId) {
        Long currentUserId = userService.getCurrentUserId();
        UserProfile profile = this.getOne(
            Wrappers.<UserProfile>lambdaQuery()
                .eq(UserProfile::getUserId, userId)
        );
        
        if (profile == null) {
            return null;
        }
        
        if (!userId.equals(currentUserId)) {
            PrivacySetting privacy = privacySettingMapper.selectOne(
                Wrappers.<PrivacySetting>lambdaQuery()
                    .eq(PrivacySetting::getUserId, userId)
            );
            
            if (privacy != null) {
                if (privacy.getShowRealName() == null || privacy.getShowRealName() == 0) {
                    profile.setRealName(null);
                }
                if (privacy.getShowPhone() == null || privacy.getShowPhone() == 0) {
                }
                if (privacy.getShowEmail() == null || privacy.getShowEmail() == 0) {
                }
                if (privacy.getShowCompany() == null || privacy.getShowCompany() == 0) {
                    profile.setCompany(null);
                    profile.setPosition(null);
                }
            }
        }
        
        return profile;
    }
}
