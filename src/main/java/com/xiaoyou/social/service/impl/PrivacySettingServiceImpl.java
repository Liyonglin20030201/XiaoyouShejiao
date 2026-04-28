package com.xiaoyou.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyou.social.entity.PrivacySetting;
import com.xiaoyou.social.mapper.PrivacySettingMapper;
import com.xiaoyou.social.service.PrivacySettingService;
import com.xiaoyou.social.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PrivacySettingServiceImpl extends ServiceImpl<PrivacySettingMapper, PrivacySetting> 
    implements PrivacySettingService {

    @Autowired
    private UserService userService;

    @Override
    public PrivacySetting getMyPrivacy() {
        Long userId = userService.getCurrentUserId();
        return this.getOne(
            Wrappers.<PrivacySetting>lambdaQuery()
                .eq(PrivacySetting::getUserId, userId)
        );
    }

    @Override
    public PrivacySetting updateMyPrivacy(PrivacySetting setting) {
        Long userId = userService.getCurrentUserId();
        PrivacySetting exist = this.getOne(
            Wrappers.<PrivacySetting>lambdaQuery()
                .eq(PrivacySetting::getUserId, userId)
        );
        
        if (exist != null) {
            exist.setShowRealName(setting.getShowRealName());
            exist.setShowPhone(setting.getShowPhone());
            exist.setShowEmail(setting.getShowEmail());
            exist.setShowCompany(setting.getShowCompany());
            exist.setAllowLocationSearch(setting.getAllowLocationSearch());
            exist.setAllowPrivateMessage(setting.getAllowPrivateMessage());
            this.updateById(exist);
            return exist;
        }
        
        setting.setUserId(userId);
        this.save(setting);
        return setting;
    }
}
