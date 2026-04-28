package com.xiaoyou.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyou.social.entity.Donation;

import java.math.BigDecimal;

public interface DonationService extends IService<Donation> {
    Donation createDonation(BigDecimal amount, String purpose, String message, Integer isAnonymous);
    Page<Donation> getMyDonations(Integer page, Integer size);
    Page<Donation> getPublicDonations(Integer page, Integer size);
    void confirmPayment(Long id);
}
