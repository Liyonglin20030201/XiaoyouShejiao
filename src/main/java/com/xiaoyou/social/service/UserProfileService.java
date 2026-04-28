package com.xiaoyou.social.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyou.social.entity.UserProfile;

public interface UserProfileService extends IService<UserProfile> {
    UserProfile getMyProfile();
    UserProfile updateMyProfile(UserProfile profile);
    UserProfile getProfileById(Long userId);
}
