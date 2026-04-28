package com.xiaoyou.social.service;

import com.xiaoyou.social.dto.LocationDTO;
import com.xiaoyou.social.dto.NearbyAlumniDTO;
import com.xiaoyou.social.entity.UserLocation;

import java.math.BigDecimal;
import java.util.List;

public interface LocationService {
    UserLocation updateLocation(Long userId, LocationDTO locationDTO);
    UserLocation getCurrentUserLocation(Long userId);
    List<NearbyAlumniDTO> getNearbyAlumni(Long userId, BigDecimal longitude, BigDecimal latitude, 
                                             Integer radius, Integer limit);
    List<NearbyAlumniDTO> getNearbyAlumniByCity(Long userId, String city, Integer limit);
}
