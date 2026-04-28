package com.xiaoyou.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyou.social.entity.JobPost;

public interface JobPostService extends IService<JobPost> {
    JobPost createJobPost(JobPost jobPost);
    JobPost updateJobPost(JobPost jobPost);
    void deleteJobPost(Long id);
    Page<JobPost> getJobPostList(Integer page, Integer size, String keyword, String location);
    JobPost getJobPostDetail(Long id);
}
