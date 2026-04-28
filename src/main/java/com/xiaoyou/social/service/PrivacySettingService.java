package com.xiaoyou.social.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyou.social.entity.PrivacySetting;

public interface PrivacySettingService extends IService<PrivacySetting> {
    PrivacySetting getMyPrivacy();
    PrivacySetting updateMyPrivacy(PrivacySetting setting);
}
