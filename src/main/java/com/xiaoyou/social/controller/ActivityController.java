package com.xiaoyou.social.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaoyou.social.common.Result;
import com.xiaoyou.social.entity.Activity;
import com.xiaoyou.social.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/activities")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @PostMapping
    public Result<Activity> createActivity(@RequestBody Activity activity) {
        Activity created = activityService.createActivity(activity);
        return Result.success(created);
    }

    @PutMapping
    public Result<Activity> updateActivity(@RequestBody Activity activity) {
        Activity updated = activityService.updateActivity(activity);
        return Result.success(updated);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteActivity(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return Result.success();
    }

    @GetMapping
    public Result<Page<Activity>> getActivityList(@RequestParam(defaultValue = "1") Integer page,
                                                    @RequestParam(defaultValue = "10") Integer size,
                                                    @RequestParam(required = false) Integer status) {
        Page<Activity> activities = activityService.getActivityList(page, size, status);
        return Result.success(activities);
    }

    @GetMapping("/{id}")
    public Result<Activity> getActivityDetail(@PathVariable Long id) {
        Activity activity = activityService.getActivityDetail(id);
        return Result.success(activity);
    }

    @PostMapping("/{activityId}/register")
    public Result<Void> register(@PathVariable Long activityId,
                                  @RequestParam(required = false) String realName,
                                  @RequestParam(required = false) String phone,
                                  @RequestParam(required = false) String remark) {
        activityService.register(activityId, realName, phone, remark);
        return Result.success();
    }

    @PostMapping("/{activityId}/cancel")
    public Result<Void> cancelRegistration(@PathVariable Long activityId) {
        activityService.cancelRegistration(activityId);
        return Result.success();
    }
}
