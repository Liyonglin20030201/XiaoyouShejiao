package com.xiaoyou.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyou.social.entity.EnterpriseVerification;

public interface EnterpriseVerificationService extends IService<EnterpriseVerification> {
    EnterpriseVerification submitVerification(EnterpriseVerification verification);
    EnterpriseVerification getMyVerification();
    Page<EnterpriseVerification> getPendingList(Integer page, Integer size);
    void approve(Long id);
    void reject(Long id, String reason);
}
