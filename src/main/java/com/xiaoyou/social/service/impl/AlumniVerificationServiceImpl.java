package com.xiaoyou.social.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyou.social.dto.AlumniVerificationDTO;
import com.xiaoyou.social.entity.AlumniVerification;
import com.xiaoyou.social.entity.User;
import com.xiaoyou.social.mapper.AlumniVerificationMapper;
import com.xiaoyou.social.mapper.UserMapper;
import com.xiaoyou.social.service.AlumniVerificationService;
import com.xiaoyou.social.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AlumniVerificationServiceImpl extends ServiceImpl<AlumniVerificationMapper, AlumniVerification> 
    implements AlumniVerificationService {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @Override
    public AlumniVerification submitVerification(AlumniVerificationDTO dto) {
        Long userId = userService.getCurrentUserId();
        
        AlumniVerification exist = this.getOne(
            Wrappers.<AlumniVerification>lambdaQuery()
                .eq(AlumniVerification::getUserId, userId)
                .in(AlumniVerification::getStatus, 0, 1)
        );
        
        if (exist != null && exist.getStatus() == 1) {
            throw new RuntimeException("您已通过校友认证，无需重复认证");
        }
        if (exist != null && exist.getStatus() == 0) {
            throw new RuntimeException("您的认证申请正在审核中，请耐心等待");
        }

        AlumniVerification verification = BeanUtil.copyProperties(dto, AlumniVerification.class);
        verification.setUserId(userId);
        verification.setStatus(0);
        this.save(verification);
        
        return verification;
    }

    @Override
    public AlumniVerification getMyVerification() {
        Long userId = userService.getCurrentUserId();
        return this.getOne(
            Wrappers.<AlumniVerification>lambdaQuery()
                .eq(AlumniVerification::getUserId, userId)
                .orderByDesc(AlumniVerification::getCreatedAt)
                .last("LIMIT 1")
        );
    }

    @Override
    public Page<AlumniVerification> getPendingList(Integer page, Integer size) {
        return this.page(
            new Page<>(page, size),
            Wrappers.<AlumniVerification>lambdaQuery()
                .eq(AlumniVerification::getStatus, 0)
                .orderByAsc(AlumniVerification::getCreatedAt)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id) {
        Long adminId = userService.getCurrentUserId();
        AlumniVerification verification = this.getById(id);
        
        if (verification == null || verification.getStatus() != 0) {
            throw new RuntimeException("认证申请不存在或已处理");
        }

        verification.setStatus(1);
        verification.setAdminId(adminId);
        verification.setVerifiedAt(LocalDateTime.now());
        this.updateById(verification);

        User user = userMapper.selectById(verification.getUserId());
        if (user != null) {
            user.setIsVerified(1);
            user.setRole(2);
            userMapper.updateById(user);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long id, String reason) {
        Long adminId = userService.getCurrentUserId();
        AlumniVerification verification = this.getById(id);
        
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
