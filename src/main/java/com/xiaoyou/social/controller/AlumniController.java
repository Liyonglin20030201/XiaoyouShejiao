package com.xiaoyou.social.controller;

import com.xiaoyou.social.common.Result;
import com.xiaoyou.social.dto.AlumniVerificationDTO;
import com.xiaoyou.social.entity.AlumniVerification;
import com.xiaoyou.social.service.AlumniVerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/alumni")
public class AlumniController {

    @Autowired
    private AlumniVerificationService alumniVerificationService;

    @PostMapping("/verify")
    public Result<AlumniVerification> submitVerification(@RequestBody AlumniVerificationDTO dto) {
        AlumniVerification verification = alumniVerificationService.submitVerification(dto);
        return Result.success(verification);
    }

    @GetMapping("/my-verification")
    public Result<AlumniVerification> getMyVerification() {
        AlumniVerification verification = alumniVerificationService.getMyVerification();
        return Result.success(verification);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('0')")
    public Result<?> getPendingList(@RequestParam(defaultValue = "1") Integer page,
                                     @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(alumniVerificationService.getPendingList(page, size));
    }

    @PostMapping("/approve/{id}")
    @PreAuthorize("hasRole('0')")
    public Result<Void> approve(@PathVariable Long id) {
        alumniVerificationService.approve(id);
        return Result.success();
    }

    @PostMapping("/reject/{id}")
    @PreAuthorize("hasRole('0')")
    public Result<Void> reject(@PathVariable Long id, @RequestBody(required = false) String reason) {
        alumniVerificationService.reject(id, reason);
        return Result.success();
    }
}
