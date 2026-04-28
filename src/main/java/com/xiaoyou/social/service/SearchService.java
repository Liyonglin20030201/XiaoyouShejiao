package com.xiaoyou.social.service;

import com.xiaoyou.social.entity.PostDocument;
import com.xiaoyou.social.entity.UserDocument;
import org.springframework.data.domain.Page;

import java.util.List;

public interface SearchService {
    Page<UserDocument> searchUsers(String keyword, int page, int size);
    Page<PostDocument> searchPosts(String keyword, int page, int size);
    void indexUser(UserDocument userDocument);
    void indexPost(PostDocument postDocument);
    void deleteUserFromIndex(Long userId);
    void deletePostFromIndex(Long postId);
    void reindexAllUsers();
    void reindexAllPosts();
}
