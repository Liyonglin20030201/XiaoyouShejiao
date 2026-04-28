package com.xiaoyou.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyou.social.entity.Activity;
import com.xiaoyou.social.entity.ActivityRegistration;
import com.xiaoyou.social.entity.UserProfile;
import com.xiaoyou.social.mapper.ActivityMapper;
import com.xiaoyou.social.mapper.ActivityRegistrationMapper;
import com.xiaoyou.social.mapper.UserProfileMapper;
import com.xiaoyou.social.service.ActivityService;
import com.xiaoyou.social.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements ActivityService {

    @Autowired
    private UserService userService;

    @Autowired
    private ActivityRegistrationMapper registrationMapper;

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Activity createActivity(Activity activity) {
        Long userId = userService.getCurrentUserId();
        activity.setUserId(userId);
        activity.setCurrentParticipants(0);
        activity.setStatus(1);
        this.save(activity);
        return activity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Activity updateActivity(Activity activity) {
        Long userId = userService.getCurrentUserId();
        Activity exist = this.getById(activity.getId());
        
        if (exist == null) {
            throw new RuntimeException("活动不存在");
        }
        if (!exist.getUserId().equals(userId)) {
            throw new RuntimeException("无权限修改该活动");
        }
        
        activity.setUserId(null);
        activity.setCurrentParticipants(null);
        this.updateById(activity);
        return this.getById(activity.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteActivity(Long id) {
        Long userId = userService.getCurrentUserId();
        Activity exist = this.getById(id);
        
        if (exist == null) {
            throw new RuntimeException("活动不存在");
        }
        if (!exist.getUserId().equals(userId)) {
            throw new RuntimeException("无权限删除该活动");
        }
        
        this.removeById(id);
    }

    @Override
    public Page<Activity> getActivityList(Integer page, Integer size, Integer status) {
        Long currentUserId = userService.getCurrentUserId();
        Page<Activity> activityPage = this.page(
            new Page<>(page, size),
            Wrappers.<Activity>lambdaQuery()
                .eq(status != null, Activity::getStatus, status)
                .orderByDesc(Activity::getCreatedAt)
        );
        
        enrichActivities(activityPage.getRecords(), currentUserId);
        return activityPage;
    }

    @Override
    public Activity getActivityDetail(Long id) {
        Long currentUserId = userService.getCurrentUserId();
        Activity activity = this.getById(id);
        
        if (activity != null) {
            UserProfile profile = userProfileMapper.selectOne(
                Wrappers.<UserProfile>lambdaQuery()
                    .eq(UserProfile::getUserId, activity.getUserId())
            );
            activity.setUserProfile(profile);
            
            ActivityRegistration registration = registrationMapper.selectOne(
                Wrappers.<ActivityRegistration>lambdaQuery()
                    .eq(ActivityRegistration::getActivityId, id)
                    .eq(ActivityRegistration::getUserId, currentUserId)
            );
            activity.setIsRegistered(registration != null && registration.getStatus() == 1);
        }
        
        return activity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(Long activityId, String realName, String phone, String remark) {
        Long userId = userService.getCurrentUserId();
        Activity activity = this.getById(activityId);
        
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        if (activity.getStatus() != 1) {
            throw new RuntimeException("活动不可报名");
        }
        if (activity.getRegistrationDeadline() != null && 
            LocalDateTime.now().isAfter(activity.getRegistrationDeadline())) {
            throw new RuntimeException("报名已截止");
        }
        if (activity.getMaxParticipants() != null && activity.getMaxParticipants() > 0 &&
            activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            throw new RuntimeException("活动名额已满");
        }

        ActivityRegistration exist = registrationMapper.selectOne(
            Wrappers.<ActivityRegistration>lambdaQuery()
                .eq(ActivityRegistration::getActivityId, activityId)
                .eq(ActivityRegistration::getUserId, userId)
        );
        
        if (exist != null) {
            if (exist.getStatus() == 1) {
                throw new RuntimeException("您已报名该活动");
            }
            exist.setStatus(1);
            exist.setRealName(realName);
            exist.setPhone(phone);
            exist.setRemark(remark);
            registrationMapper.updateById(exist);
        } else {
            ActivityRegistration registration = new ActivityRegistration();
            registration.setActivityId(activityId);
            registration.setUserId(userId);
            registration.setRealName(realName);
            registration.setPhone(phone);
            registration.setRemark(remark);
            registration.setStatus(1);
            registrationMapper.insert(registration);
        }

        activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
        this.updateById(activity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelRegistration(Long activityId) {
        Long userId = userService.getCurrentUserId();
        Activity activity = this.getById(activityId);
        
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }

        ActivityRegistration registration = registrationMapper.selectOne(
            Wrappers.<ActivityRegistration>lambdaQuery()
                .eq(ActivityRegistration::getActivityId, activityId)
                .eq(ActivityRegistration::getUserId, userId)
        );
        
        if (registration == null || registration.getStatus() != 1) {
            throw new RuntimeException("您未报名该活动");
        }

        registration.setStatus(0);
        registrationMapper.updateById(registration);

        activity.setCurrentParticipants(Math.max(0, activity.getCurrentParticipants() - 1));
        this.updateById(activity);
    }

    private void enrichActivities(List<Activity> activities, Long currentUserId) {
        if (activities.isEmpty()) {
            return;
        }
        
        Set<Long> userIds = activities.stream().map(Activity::getUserId).collect(Collectors.toSet());
        Set<Long> activityIds = activities.stream().map(Activity::getId).collect(Collectors.toSet());

        Map<Long, UserProfile> profileMap = userProfileMapper.selectList(
            Wrappers.<UserProfile>lambdaQuery()
                .in(UserProfile::getUserId, userIds)
        ).stream().collect(Collectors.toMap(UserProfile::getUserId, p -> p));

        Set<Long> registeredActivityIds = registrationMapper.selectList(
            Wrappers.<ActivityRegistration>lambdaQuery()
                .eq(ActivityRegistration::getUserId, currentUserId)
                .eq(ActivityRegistration::getStatus, 1)
                .in(ActivityRegistration::getActivityId, activityIds)
        ).stream().map(ActivityRegistration::getActivityId).collect(Collectors.toSet());

        for (Activity activity : activities) {
            activity.setUserProfile(profileMap.get(activity.getUserId()));
            activity.setIsRegistered(registeredActivityIds.contains(activity.getId()));
        }
    }
}
