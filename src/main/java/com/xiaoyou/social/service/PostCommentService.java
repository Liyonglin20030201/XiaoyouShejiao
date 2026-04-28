package com.xiaoyou.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyou.social.entity.PostComment;

public interface PostCommentService extends IService<PostComment> {
    PostComment addComment(Long postId, Long parentId, Long replyToId, String content);
    void deleteComment(Long id);
    Page<PostComment> getComments(Long postId, Integer page, Integer size);
}
