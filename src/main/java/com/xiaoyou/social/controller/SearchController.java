package com.xiaoyou.social.controller;

import com.xiaoyou.social.common.Result;
import com.xiaoyou.social.entity.PostDocument;
import com.xiaoyou.social.entity.UserDocument;
import com.xiaoyou.social.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/search")
public class SearchController {

    @Autowired
    private SearchService searchService;

    @GetMapping("/users")
    public Result<Page<UserDocument>> searchUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<UserDocument> result = searchService.searchUsers(keyword, page, size);
        return Result.success(result);
    }

    @GetMapping("/posts")
    public Result<Page<PostDocument>> searchPosts(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<PostDocument> result = searchService.searchPosts(keyword, page, size);
        return Result.success(result);
    }

    @GetMapping("/all")
    public Result<SearchAllResult> searchAll(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<UserDocument> users = searchService.searchUsers(keyword, page, size);
        Page<PostDocument> posts = searchService.searchPosts(keyword, page, size);
        
        SearchAllResult result = new SearchAllResult();
        result.setUsers(users);
        result.setPosts(posts);
        
        return Result.success(result);
    }

    @PostMapping("/reindex/users")
    @PreAuthorize("hasRole('0')")
    public Result<Void> reindexUsers() {
        searchService.reindexAllUsers();
        return Result.success();
    }

    @PostMapping("/reindex/posts")
    @PreAuthorize("hasRole('0')")
    public Result<Void> reindexPosts() {
        searchService.reindexAllPosts();
        return Result.success();
    }

    public static class SearchAllResult {
        private Page<UserDocument> users;
        private Page<PostDocument> posts;

        public Page<UserDocument> getUsers() {
            return users;
        }

        public void setUsers(Page<UserDocument> users) {
            this.users = users;
        }

        public Page<PostDocument> getPosts() {
            return posts;
        }

        public void setPosts(Page<PostDocument> posts) {
            this.posts = posts;
        }
    }
}
