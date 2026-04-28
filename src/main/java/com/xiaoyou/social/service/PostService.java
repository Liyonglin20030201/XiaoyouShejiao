package com.xiaoyou.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyou.social.dto.PostDTO;
import com.xiaoyou.social.entity.Post;

public interface PostService extends IService<Post> {
    Post createPost(PostDTO dto);
    void deletePost(Long id);
    Page<Post> getFeed(Integer page, Integer size);
    Page<Post> getUserPosts(Long userId, Integer page, Integer size);
    Post getPostDetail(Long id);
    void toggleLike(Long postId);
}
