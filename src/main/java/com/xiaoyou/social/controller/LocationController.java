package com.xiaoyou.social.controller;

import com.xiaoyou.social.common.Result;
import com.xiaoyou.social.dto.LocationDTO;
import com.xiaoyou.social.dto.NearbyAlumniDTO;
import com.xiaoyou.social.entity.UserLocation;
import com.xiaoyou.social.security.util.JwtTokenUtil;
import com.xiaoyou.social.service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/location")
public class LocationController {

    @Autowired
    private LocationService locationService;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @PostMapping("/update")
    public Result<UserLocation> updateLocation(@RequestBody LocationDTO locationDTO, 
                                                HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        UserLocation location = locationService.updateLocation(userId, locationDTO);
        return Result.success(location);
    }

    @GetMapping("/my")
    public Result<UserLocation> getMyLocation(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        UserLocation location = locationService.getCurrentUserLocation(userId);
        return Result.success(location);
    }

    @GetMapping("/nearby")
    public Result<List<NearbyAlumniDTO>> getNearbyAlumni(
            @RequestParam BigDecimal longitude,
            @RequestParam BigDecimal latitude,
            @RequestParam(required = false, defaultValue = "50") Integer radius,
            @RequestParam(required = false, defaultValue = "100") Integer limit,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        List<NearbyAlumniDTO> alumni = locationService.getNearbyAlumni(userId, longitude, latitude, radius, limit);
        return Result.success(alumni);
    }

    @GetMapping("/city")
    public Result<List<NearbyAlumniDTO>> getNearbyAlumniByCity(
            @RequestParam String city,
            @RequestParam(required = false, defaultValue = "100") Integer limit,
            HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        List<NearbyAlumniDTO> alumni = locationService.getNearbyAlumniByCity(userId, city, limit);
        return Result.success(alumni);
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        String token = jwtTokenUtil.getTokenFromRequest(request);
        return jwtTokenUtil.getUserIdFromToken(token);
    }
}
