package com.xiaoyou.social.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaoyou.social.common.Result;
import com.xiaoyou.social.entity.JobPost;
import com.xiaoyou.social.service.JobPostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/jobs")
public class JobController {

    @Autowired
    private JobPostService jobPostService;

    @PostMapping
    public Result<JobPost> createJobPost(@RequestBody JobPost jobPost) {
        JobPost created = jobPostService.createJobPost(jobPost);
        return Result.success(created);
    }

    @PutMapping
    public Result<JobPost> updateJobPost(@RequestBody JobPost jobPost) {
        JobPost updated = jobPostService.updateJobPost(jobPost);
        return Result.success(updated);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteJobPost(@PathVariable Long id) {
        jobPostService.deleteJobPost(id);
        return Result.success();
    }

    @GetMapping
    public Result<Page<JobPost>> getJobPostList(@RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "10") Integer size,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String location) {
        Page<JobPost> jobPosts = jobPostService.getJobPostList(page, size, keyword, location);
        return Result.success(jobPosts);
    }

    @GetMapping("/{id}")
    public Result<JobPost> getJobPostDetail(@PathVariable Long id) {
        JobPost jobPost = jobPostService.getJobPostDetail(id);
        return Result.success(jobPost);
    }
}
