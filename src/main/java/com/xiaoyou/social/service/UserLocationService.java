package com.xiaoyou.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyou.social.entity.UserLocation;
import com.xiaoyou.social.entity.UserProfile;

import java.math.BigDecimal;
import java.util.List;

public interface UserLocationService extends IService<UserLocation> {
    void updateLocation(BigDecimal longitude, BigDecimal latitude, String province, String city, String district, String address);
    List<UserProfile> findNearbyUsers(BigDecimal longitude, BigDecimal latitude, Double radius);
    List<UserProfile> findUsersByCity(String city);
}
