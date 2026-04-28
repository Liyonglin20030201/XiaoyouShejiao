package com.xiaoyou.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyou.social.entity.JobPost;
import com.xiaoyou.social.entity.UserProfile;
import com.xiaoyou.social.mapper.JobPostMapper;
import com.xiaoyou.social.mapper.UserProfileMapper;
import com.xiaoyou.social.service.JobPostService;
import com.xiaoyou.social.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class JobPostServiceImpl extends ServiceImpl<JobPostMapper, JobPost> implements JobPostService {

    @Autowired
    private UserService userService;

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public JobPost createJobPost(JobPost jobPost) {
        Long userId = userService.getCurrentUserId();
        jobPost.setUserId(userId);
        jobPost.setViewCount(0);
        jobPost.setStatus(1);
        this.save(jobPost);
        return jobPost;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public JobPost updateJobPost(JobPost jobPost) {
        Long userId = userService.getCurrentUserId();
        JobPost exist = this.getById(jobPost.getId());
        
        if (exist == null) {
            throw new RuntimeException("招聘信息不存在");
        }
        if (!exist.getUserId().equals(userId)) {
            throw new RuntimeException("无权限修改该招聘信息");
        }
        
        jobPost.setUserId(null);
        jobPost.setViewCount(null);
        this.updateById(jobPost);
        return this.getById(jobPost.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteJobPost(Long id) {
        Long userId = userService.getCurrentUserId();
        JobPost exist = this.getById(id);
        
        if (exist == null) {
            throw new RuntimeException("招聘信息不存在");
        }
        if (!exist.getUserId().equals(userId)) {
            throw new RuntimeException("无权限删除该招聘信息");
        }
        
        this.removeById(id);
    }

    @Override
    public Page<JobPost> getJobPostList(Integer page, Integer size, String keyword, String location) {
        Long currentUserId = userService.getCurrentUserId();
        Page<JobPost> jobPostPage = this.page(
            new Page<>(page, size),
            Wrappers.<JobPost>lambdaQuery()
                .eq(JobPost::getStatus, 1)
                .like(StringUtils.isNotBlank(keyword), JobPost::getPositionName, keyword)
                .or()
                .like(StringUtils.isNotBlank(keyword), JobPost::getCompanyName, keyword)
                .like(StringUtils.isNotBlank(location), JobPost::getLocation, location)
                .orderByDesc(JobPost::getCreatedAt)
        );
        
        enrichJobPosts(jobPostPage.getRecords());
        return jobPostPage;
    }

    @Override
    public JobPost getJobPostDetail(Long id) {
        JobPost jobPost = this.getById(id);
        
        if (jobPost != null) {
            UserProfile profile = userProfileMapper.selectOne(
                Wrappers.<UserProfile>lambdaQuery()
                    .eq(UserProfile::getUserId, jobPost.getUserId())
            );
            jobPost.setUserProfile(profile);
            
            jobPost.setViewCount(jobPost.getViewCount() + 1);
            this.updateById(jobPost);
        }
        
        return jobPost;
    }

    private void enrichJobPosts(List<JobPost> jobPosts) {
        if (jobPosts.isEmpty()) {
            return;
        }
        
        Set<Long> userIds = jobPosts.stream().map(JobPost::getUserId).collect(Collectors.toSet());

        Map<Long, UserProfile> profileMap = userProfileMapper.selectList(
            Wrappers.<UserProfile>lambdaQuery()
                .in(UserProfile::getUserId, userIds)
        ).stream().collect(Collectors.toMap(UserProfile::getUserId, p -> p));

        for (JobPost jobPost : jobPosts) {
            jobPost.setUserProfile(profileMap.get(jobPost.getUserId()));
        }
    }
}
