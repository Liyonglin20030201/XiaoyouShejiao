package com.xiaoyou.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyou.social.entity.Activity;

public interface ActivityService extends IService<Activity> {
    Activity createActivity(Activity activity);
    Activity updateActivity(Activity activity);
    void deleteActivity(Long id);
    Page<Activity> getActivityList(Integer page, Integer size, Integer status);
    Activity getActivityDetail(Long id);
    void register(Long activityId, String realName, String phone, String remark);
    void cancelRegistration(Long activityId);
}
