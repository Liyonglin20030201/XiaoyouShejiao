package com.xiaoyou.social.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaoyou.social.common.Result;
import com.xiaoyou.social.entity.Donation;
import com.xiaoyou.social.entity.EnterpriseVerification;
import com.xiaoyou.social.entity.UserProfile;
import com.xiaoyou.social.service.DonationService;
import com.xiaoyou.social.service.EnterpriseVerificationService;
import com.xiaoyou.social.service.UserLocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
public class MiscController {

    @Autowired
    private UserLocationService userLocationService;

    @Autowired
    private EnterpriseVerificationService enterpriseVerificationService;

    @Autowired
    private DonationService donationService;

    @PostMapping("/location/update")
    public Result<Void> updateLocation(@RequestParam(required = false) BigDecimal longitude,
                                        @RequestParam(required = false) BigDecimal latitude,
                                        @RequestParam(required = false) String province,
                                        @RequestParam(required = false) String city,
                                        @RequestParam(required = false) String district,
                                        @RequestParam(required = false) String address) {
        userLocationService.updateLocation(longitude, latitude, province, city, district, address);
        return Result.success();
    }

    @GetMapping("/location/nearby")
    public Result<List<UserProfile>> findNearbyUsers(@RequestParam(required = false) BigDecimal longitude,
                                                       @RequestParam(required = false) BigDecimal latitude,
                                                       @RequestParam(required = false, defaultValue = "50") Double radius) {
        List<UserProfile> users = userLocationService.findNearbyUsers(longitude, latitude, radius);
        return Result.success(users);
    }

    @GetMapping("/location/city/{city}")
    public Result<List<UserProfile>> findUsersByCity(@PathVariable String city) {
        List<UserProfile> users = userLocationService.findUsersByCity(city);
        return Result.success(users);
    }

    @PostMapping("/enterprise/verify")
    public Result<EnterpriseVerification> submitEnterpriseVerification(@RequestBody EnterpriseVerification verification) {
        EnterpriseVerification result = enterpriseVerificationService.submitVerification(verification);
        return Result.success(result);
    }

    @GetMapping("/enterprise/my-verification")
    public Result<EnterpriseVerification> getMyEnterpriseVerification() {
        EnterpriseVerification verification = enterpriseVerificationService.getMyVerification();
        return Result.success(verification);
    }

    @GetMapping("/enterprise/pending")
    @PreAuthorize("hasRole('0')")
    public Result<Page<EnterpriseVerification>> getPendingEnterpriseList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<EnterpriseVerification> list = enterpriseVerificationService.getPendingList(page, size);
        return Result.success(list);
    }

    @PostMapping("/enterprise/approve/{id}")
    @PreAuthorize("hasRole('0')")
    public Result<Void> approveEnterprise(@PathVariable Long id) {
        enterpriseVerificationService.approve(id);
        return Result.success();
    }

    @PostMapping("/enterprise/reject/{id}")
    @PreAuthorize("hasRole('0')")
    public Result<Void> rejectEnterprise(@PathVariable Long id, @RequestBody(required = false) String reason) {
        enterpriseVerificationService.reject(id, reason);
        return Result.success();
    }

    @PostMapping("/donation/create")
    public Result<Donation> createDonation(@RequestParam BigDecimal amount,
                                            @RequestParam(required = false) String purpose,
                                            @RequestParam(required = false) String message,
                                            @RequestParam(required = false, defaultValue = "0") Integer isAnonymous) {
        Donation donation = donationService.createDonation(amount, purpose, message, isAnonymous);
        return Result.success(donation);
    }

    @GetMapping("/donation/my")
    public Result<Page<Donation>> getMyDonations(@RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "10") Integer size) {
        Page<Donation> donations = donationService.getMyDonations(page, size);
        return Result.success(donations);
    }

    @GetMapping("/donation/public")
    public Result<Page<Donation>> getPublicDonations(@RequestParam(defaultValue = "1") Integer page,
                                                       @RequestParam(defaultValue = "10") Integer size) {
        Page<Donation> donations = donationService.getPublicDonations(page, size);
        return Result.success(donations);
    }

    @PostMapping("/donation/confirm/{id}")
    public Result<Void> confirmPayment(@PathVariable Long id) {
        donationService.confirmPayment(id);
        return Result.success();
    }
}
