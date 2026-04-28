package com.xiaoyou.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyou.social.entity.EnterpriseVerification;
import com.xiaoyou.social.entity.User;
import com.xiaoyou.social.mapper.EnterpriseVerificationMapper;
import com.xiaoyou.social.mapper.UserMapper;
import com.xiaoyou.social.service.EnterpriseVerificationService;
import com.xiaoyou.social.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class EnterpriseVerificationServiceImpl extends ServiceImpl<EnterpriseVerificationMapper, EnterpriseVerification> 
    implements EnterpriseVerificationService {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @Override
    public EnterpriseVerification submitVerification(EnterpriseVerification verification) {
        Long userId = userService.getCurrentUserId();
        
        EnterpriseVerification exist = this.getOne(
            Wrappers.<EnterpriseVerification>lambdaQuery()
                .eq(EnterpriseVerification::getUserId, userId)
                .in(EnterpriseVerification::getStatus, 0, 1)
        );
        
        if (exist != null && exist.getStatus() == 1) {
            throw new RuntimeException("您已通过企业认证，无需重复认证");
        }
        if (exist != null && exist.getStatus() == 0) {
            throw new RuntimeException("您的认证申请正在审核中，请耐心等待");
        }

        verification.setUserId(userId);
        verification.setStatus(0);
        this.save(verification);
        
        return verification;
    }

    @Override
    public EnterpriseVerification getMyVerification() {
        Long userId = userService.getCurrentUserId();
        return this.getOne(
            Wrappers.<EnterpriseVerification>lambdaQuery()
                .eq(EnterpriseVerification::getUserId, userId)
                .orderByDesc(EnterpriseVerification::getCreatedAt)
                .last("LIMIT 1")
        );
    }

    @Override
    public Page<EnterpriseVerification> getPendingList(Integer page, Integer size) {
        return this.page(
            new Page<>(page, size),
            Wrappers.<EnterpriseVerification>lambdaQuery()
                .eq(EnterpriseVerification::getStatus, 0)
                .orderByAsc(EnterpriseVerification::getCreatedAt)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id) {
        Long adminId = userService.getCurrentUserId();
        EnterpriseVerification verification = this.getById(id);
        
        if (verification == null || verification.getStatus() != 0) {
            throw new RuntimeException("认证申请不存在或已处理");
        }

        verification.setStatus(1);
        verification.setAdminId(adminId);
        verification.setVerifiedAt(LocalDateTime.now());
        this.updateById(verification);

        User user = userMapper.selectById(verification.getUserId());
        if (user != null) {
            user.setRole(3);
            userMapper.updateById(user);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long id, String reason) {
        Long adminId = userService.getCurrentUserId();
        EnterpriseVerification verification = this.getById(id);
        
        if (verification == null || verification.getStatus() != 0) {
            throw new RuntimeException("认证申请不存在或已处理");
        }

        verification.setStatus(2);
        verification.setRejectReason(reason);
        verification.setAdminId(adminId);
        verification.setVerifiedAt(LocalDateTime.now());
        this.updateById(verification);
    }
}
