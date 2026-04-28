package com.xiaoyou.social.controller;

import com.xiaoyou.social.common.Result;
import com.xiaoyou.social.entity.PrivacySetting;
import com.xiaoyou.social.entity.UserProfile;
import com.xiaoyou.social.service.PrivacySettingService;
import com.xiaoyou.social.service.UserProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/profile")
public class ProfileController {

    @Autowired
    private UserProfileService userProfileService;

    @Autowired
    private PrivacySettingService privacySettingService;

    @GetMapping("/my")
    public Result<UserProfile> getMyProfile() {
        UserProfile profile = userProfileService.getMyProfile();
        return Result.success(profile);
    }

    @PutMapping("/my")
    public Result<UserProfile> updateMyProfile(@RequestBody UserProfile profile) {
        UserProfile updated = userProfileService.updateMyProfile(profile);
        return Result.success(updated);
    }

    @GetMapping("/{userId}")
    public Result<UserProfile> getProfileById(@PathVariable Long userId) {
        UserProfile profile = userProfileService.getProfileById(userId);
        return Result.success(profile);
    }

    @GetMapping("/privacy")
    public Result<PrivacySetting> getMyPrivacy() {
        PrivacySetting setting = privacySettingService.getMyPrivacy();
        return Result.success(setting);
    }

    @PutMapping("/privacy")
    public Result<PrivacySetting> updateMyPrivacy(@RequestBody PrivacySetting setting) {
        PrivacySetting updated = privacySettingService.updateMyPrivacy(setting);
        return Result.success(updated);
    }
}
