package com.xiaoyou.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyou.social.dto.AlumniVerificationDTO;
import com.xiaoyou.social.entity.AlumniVerification;

public interface AlumniVerificationService extends IService<AlumniVerification> {
    AlumniVerification submitVerification(AlumniVerificationDTO dto);
    AlumniVerification getMyVerification();
    Page<AlumniVerification> getPendingList(Integer page, Integer size);
    void approve(Long id);
    void reject(Long id, String reason);
}
