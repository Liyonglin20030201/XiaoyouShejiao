package com.xiaoyou.social.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaoyou.social.common.Result;
import com.xiaoyou.social.dto.PostDTO;
import com.xiaoyou.social.entity.Post;
import com.xiaoyou.social.entity.PostComment;
import com.xiaoyou.social.service.PostCommentService;
import com.xiaoyou.social.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/posts")
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private PostCommentService postCommentService;

    @PostMapping
    public Result<Post> createPost(@RequestBody PostDTO dto) {
        Post post = postService.createPost(dto);
        return Result.success(post);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        postService.deletePost(id);
        return Result.success();
    }

    @GetMapping("/feed")
    public Result<Page<Post>> getFeed(@RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer size) {
        Page<Post> feed = postService.getFeed(page, size);
        return Result.success(feed);
    }

    @GetMapping("/user/{userId}")
    public Result<Page<Post>> getUserPosts(@PathVariable Long userId,
                                            @RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer size) {
        Page<Post> posts = postService.getUserPosts(userId, page, size);
        return Result.success(posts);
    }

    @GetMapping("/{id}")
    public Result<Post> getPostDetail(@PathVariable Long id) {
        Post post = postService.getPostDetail(id);
        return Result.success(post);
    }

    @PostMapping("/{postId}/like")
    public Result<Void> toggleLike(@PathVariable Long postId) {
        postService.toggleLike(postId);
        return Result.success();
    }

    @PostMapping("/{postId}/comments")
    public Result<PostComment> addComment(@PathVariable Long postId,
                                            @RequestParam(required = false) Long parentId,
                                            @RequestParam(required = false) Long replyToId,
                                            @RequestBody String content) {
        PostComment comment = postCommentService.addComment(postId, parentId, replyToId, 
            content.replace("\"", ""));
        return Result.success(comment);
    }

    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        postCommentService.deleteComment(id);
        return Result.success();
    }

    @GetMapping("/{postId}/comments")
    public Result<Page<PostComment>> getComments(@PathVariable Long postId,
                                                   @RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "10") Integer size) {
        Page<PostComment> comments = postCommentService.getComments(postId, page, size);
        return Result.success(comments);
    }
}
