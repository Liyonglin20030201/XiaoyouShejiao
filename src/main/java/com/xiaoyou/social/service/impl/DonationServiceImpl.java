package com.xiaoyou.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyou.social.entity.Donation;
import com.xiaoyou.social.mapper.DonationMapper;
import com.xiaoyou.social.service.DonationService;
import com.xiaoyou.social.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class DonationServiceImpl extends ServiceImpl<DonationMapper, Donation> implements DonationService {

    @Autowired
    private UserService userService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Donation createDonation(BigDecimal amount, String purpose, String message, Integer isAnonymous) {
        Long userId = userService.getCurrentUserId();
        
        Donation donation = new Donation();
        donation.setUserId(userId);
        donation.setAmount(amount);
        donation.setPurpose(purpose);
        donation.setMessage(message);
        donation.setIsAnonymous(isAnonymous);
        donation.setStatus(0);
        this.save(donation);
        
        return donation;
    }

    @Override
    public Page<Donation> getMyDonations(Integer page, Integer size) {
        Long userId = userService.getCurrentUserId();
        return this.page(
            new Page<>(page, size),
            Wrappers.<Donation>lambdaQuery()
                .eq(Donation::getUserId, userId)
                .orderByDesc(Donation::getCreatedAt)
        );
    }

    @Override
    public Page<Donation> getPublicDonations(Integer page, Integer size) {
        return this.page(
            new Page<>(page, size),
            Wrappers.<Donation>lambdaQuery()
                .eq(Donation::getStatus, 1)
                .orderByDesc(Donation::getCreatedAt)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmPayment(Long id) {
        Donation donation = this.getById(id);
        
        if (donation == null || donation.getStatus() != 0) {
            throw new RuntimeException("捐赠记录不存在或已处理");
        }

        donation.setStatus(1);
        donation.setPayTime(LocalDateTime.now());
        this.updateById(donation);
    }
}
