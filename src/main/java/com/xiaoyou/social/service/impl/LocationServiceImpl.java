package com.xiaoyou.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xiaoyou.social.dto.LocationDTO;
import com.xiaoyou.social.dto.NearbyAlumniDTO;
import com.xiaoyou.social.entity.User;
import com.xiaoyou.social.entity.UserLocation;
import com.xiaoyou.social.entity.UserProfile;
import com.xiaoyou.social.mapper.UserLocationMapper;
import com.xiaoyou.social.mapper.UserMapper;
import com.xiaoyou.social.mapper.UserProfileMapper;
import com.xiaoyou.social.service.LocationService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LocationServiceImpl implements LocationService {

    @Autowired
    private UserLocationMapper userLocationMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserProfileMapper userProfileMapper;

    private static final double EARTH_RADIUS = 6371.0;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserLocation updateLocation(Long userId, LocationDTO locationDTO) {
        UserLocation existing = userLocationMapper.selectOne(
            Wrappers.<UserLocation>lambdaQuery()
                .eq(UserLocation::getUserId, userId)
        );

        if (existing == null) {
            UserLocation newLocation = new UserLocation();
            newLocation.setUserId(userId);
            newLocation.setLongitude(locationDTO.getLongitude());
            newLocation.setLatitude(locationDTO.getLatitude());
            newLocation.setProvince(locationDTO.getProvince());
            newLocation.setCity(locationDTO.getCity());
            newLocation.setDistrict(locationDTO.getDistrict());
            newLocation.setAddress(locationDTO.getAddress());
            userLocationMapper.insert(newLocation);
            return newLocation;
        } else {
            existing.setLongitude(locationDTO.getLongitude());
            existing.setLatitude(locationDTO.getLatitude());
            existing.setProvince(locationDTO.getProvince());
            existing.setCity(locationDTO.getCity());
            existing.setDistrict(locationDTO.getDistrict());
            existing.setAddress(locationDTO.getAddress());
            userLocationMapper.updateById(existing);
            return existing;
        }
    }

    @Override
    public UserLocation getCurrentUserLocation(Long userId) {
        return userLocationMapper.selectOne(
            Wrappers.<UserLocation>lambdaQuery()
                .eq(UserLocation::getUserId, userId)
        );
    }

    @Override
    public List<NearbyAlumniDTO> getNearbyAlumni(Long userId, BigDecimal longitude, BigDecimal latitude, 
                                                    Integer radius, Integer limit) {
        if (radius == null) radius = 50;
        if (limit == null) limit = 100;

        List<UserLocation> locations = userLocationMapper.selectList(
            Wrappers.<UserLocation>lambdaQuery()
                .ne(UserLocation::getUserId, userId)
                .isNotNull(UserLocation::getLongitude)
                .isNotNull(UserLocation::getLatitude)
        );

        List<NearbyAlumniDTO> result = new ArrayList<>();
        double lng = longitude.doubleValue();
        double lat = latitude.doubleValue();

        for (UserLocation location : locations) {
            double distance = calculateDistance(
                lng, lat,
                location.getLongitude().doubleValue(),
                location.getLatitude().doubleValue()
            );

            if (distance <= radius) {
                result.add(buildNearbyAlumniDTO(location, distance));
            }
        }

        result.sort((a, b) -> Double.compare(a.getDistance(), b.getDistance()));

        return result.stream().limit(limit).collect(Collectors.toList());
    }

    @Override
    public List<NearbyAlumniDTO> getNearbyAlumniByCity(Long userId, String city, Integer limit) {
        if (limit == null) limit = 100;

        List<UserLocation> locations = userLocationMapper.selectList(
            Wrappers.<UserLocation>lambdaQuery()
                .ne(UserLocation::getUserId, userId)
                .eq(UserLocation::getCity, city)
                .isNotNull(UserLocation::getLongitude)
                .isNotNull(UserLocation::getLatitude)
        );

        List<NearbyAlumniDTO> result = new ArrayList<>();
        for (UserLocation location : locations) {
            result.add(buildNearbyAlumniDTO(location, 0.0));
        }

        return result.stream().limit(limit).collect(Collectors.toList());
    }

    private double calculateDistance(double lng1, double lat1, double lng2, double lat2) {
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);
        double a = radLat1 - radLat2;
        double b = Math.toRadians(lng1) - Math.toRadians(lng2);

        double s = 2 * Math.asin(Math.sqrt(
            Math.pow(Math.sin(a / 2), 2) +
            Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(b / 2), 2)
        ));

        s = s * EARTH_RADIUS;
        return Math.round(s * 10000.0) / 10000.0;
    }

    private NearbyAlumniDTO buildNearbyAlumniDTO(UserLocation location, Double distance) {
        NearbyAlumniDTO dto = new NearbyAlumniDTO();
        dto.setUserId(location.getUserId());
        dto.setLongitude(location.getLongitude());
        dto.setLatitude(location.getLatitude());
        dto.setDistance(distance);

        User user = userMapper.selectById(location.getUserId());
        if (user != null) {
            dto.setUsername(user.getUsername());
            dto.setIsVerified(user.getIsVerified());
        }

        UserProfile profile = userProfileMapper.selectOne(
            Wrappers.<UserProfile>lambdaQuery()
                .eq(UserProfile::getUserId, location.getUserId())
        );

        if (profile != null) {
            dto.setRealName(profile.getRealName());
            dto.setAvatar(profile.getAvatar());
            dto.setMajor(profile.getMajor());
            dto.setDepartment(profile.getDepartment());
            dto.setGraduateYear(profile.getGraduateYear());
            dto.setCompany(profile.getCompany());
            dto.setPosition(profile.getPosition());
            dto.setCurrentCity(profile.getCurrentCity());
            dto.setBio(profile.getBio());
        }

        return dto;
    }
}
