package com.xiaoyou.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyou.social.entity.PrivacySetting;
import com.xiaoyou.social.entity.UserLocation;
import com.xiaoyou.social.entity.UserProfile;
import com.xiaoyou.social.mapper.PrivacySettingMapper;
import com.xiaoyou.social.mapper.UserLocationMapper;
import com.xiaoyou.social.mapper.UserProfileMapper;
import com.xiaoyou.social.service.UserLocationService;
import com.xiaoyou.social.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserLocationServiceImpl extends ServiceImpl<UserLocationMapper, UserLocation> 
    implements UserLocationService {

    @Autowired
    private UserService userService;

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Autowired
    private PrivacySettingMapper privacySettingMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateLocation(BigDecimal longitude, BigDecimal latitude, String province, String city, 
                                String district, String address) {
        Long userId = userService.getCurrentUserId();
        
        UserLocation exist = this.getOne(
            Wrappers.<UserLocation>lambdaQuery()
                .eq(UserLocation::getUserId, userId)
        );

        if (exist != null) {
            exist.setLongitude(longitude);
            exist.setLatitude(latitude);
            exist.setProvince(province);
            exist.setCity(city);
            exist.setDistrict(district);
            exist.setAddress(address);
            this.updateById(exist);
        } else {
            UserLocation location = new UserLocation();
            location.setUserId(userId);
            location.setLongitude(longitude);
            location.setLatitude(latitude);
            location.setProvince(province);
            location.setCity(city);
            location.setDistrict(district);
            location.setAddress(address);
            this.save(location);
        }
    }

    @Override
    public List<UserProfile> findNearbyUsers(BigDecimal longitude, BigDecimal latitude, Double radius) {
        Long currentUserId = userService.getCurrentUserId();
        
        List<UserLocation> locations = this.list(
            Wrappers.<UserLocation>lambdaQuery()
                .ne(UserLocation::getUserId, currentUserId)
                .isNotNull(UserLocation::getLongitude)
                .isNotNull(UserLocation::getLatitude)
        );

        if (radius == null) {
            radius = 50.0;
        }

        List<Long> nearbyUserIds = locations.stream()
            .filter(loc -> calculateDistance(
                longitude.doubleValue(), latitude.doubleValue(),
                loc.getLongitude().doubleValue(), loc.getLatitude().doubleValue()
            ) <= radius)
            .map(UserLocation::getUserId)
            .collect(Collectors.toList());

        return filterByPrivacyAndGetProfiles(nearbyUserIds);
    }

    @Override
    public List<UserProfile> findUsersByCity(String city) {
        if (StringUtils.isBlank(city)) {
            return List.of();
        }

        Long currentUserId = userService.getCurrentUserId();
        
        List<UserLocation> locations = this.list(
            Wrappers.<UserLocation>lambdaQuery()
                .ne(UserLocation::getUserId, currentUserId)
                .like(UserLocation::getCity, city)
        );

        List<Long> userIds = locations.stream()
            .map(UserLocation::getUserId)
            .collect(Collectors.toList());

        return filterByPrivacyAndGetProfiles(userIds);
    }

    private List<UserProfile> filterByPrivacyAndGetProfiles(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return List.of();
        }

        Set<Long> allowedUserIds = privacySettingMapper.selectList(
            Wrappers.<PrivacySetting>lambdaQuery()
                .in(PrivacySetting::getUserId, userIds)
                .eq(PrivacySetting::getAllowLocationSearch, 1)
        ).stream().map(PrivacySetting::getUserId).collect(Collectors.toSet());

        if (allowedUserIds.isEmpty()) {
            return List.of();
        }

        return userProfileMapper.selectList(
            Wrappers.<UserProfile>lambdaQuery()
                .in(UserProfile::getUserId, allowedUserIds)
        );
    }

    private double calculateDistance(double lon1, double lat1, double lon2, double lat2) {
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);
        double a = radLat1 - radLat2;
        double b = Math.toRadians(lon1) - Math.toRadians(lon2);
        double s = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2) +
            Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(b / 2), 2)));
        s = s * 6378.137;
        return Math.round(s * 10000d) / 10000d;
    }
}
