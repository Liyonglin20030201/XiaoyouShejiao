package com.xiaoyou.social.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaoyou.social.common.Result;
import com.xiaoyou.social.entity.*;
import com.xiaoyou.social.service.CircleService;
import com.xiaoyou.social.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/circles")
public class CircleController {

    @Autowired
    private CircleService circleService;

    @Autowired
    private UserService userService;

    @PostMapping("/create")
    public Result<Circle> createCircle(
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String avatar,
            @RequestParam(required = false) String coverImage,
            @RequestParam(required = false, defaultValue = "0") Integer isPrivate,
            @RequestParam(required = false, defaultValue = "0") Integer needReview) {
        Long userId = userService.getCurrentUserId();
        Circle circle = circleService.createCircle(userId, name, description, category, 
                avatar, coverImage, isPrivate, needReview);
        return Result.success(circle);
    }

    @PutMapping("/{circleId}")
    public Result<Circle> updateCircle(
            @PathVariable Long circleId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String avatar,
            @RequestParam(required = false) String coverImage,
            @RequestParam(required = false) String announcement) {
        Long userId = userService.getCurrentUserId();
        Circle circle = circleService.updateCircle(circleId, userId, name, description, 
                avatar, coverImage, announcement);
        return Result.success(circle);
    }

    @PostMapping("/{circleId}/disband")
    public Result<Void> disbandCircle(@PathVariable Long circleId) {
        Long userId = userService.getCurrentUserId();
        circleService.disbandCircle(circleId, userId);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<Page<Circle>> getCircleList(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Circle> circles = circleService.getCircleList(category, keyword, page, size);
        return Result.success(circles);
    }

    @GetMapping("/my/joined")
    public Result<Page<Circle>> getMyJoinedCircles(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = userService.getCurrentUserId();
        Page<Circle> circles = circleService.getMyJoinedCircles(userId, page, size);
        return Result.success(circles);
    }

    @GetMapping("/my/created")
    public Result<Page<Circle>> getMyCreatedCircles(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = userService.getCurrentUserId();
        Page<Circle> circles = circleService.getMyCreatedCircles(userId, page, size);
        return Result.success(circles);
    }

    @GetMapping("/{circleId}")
    public Result<Circle> getCircleDetail(@PathVariable Long circleId) {
        Long userId = userService.getCurrentUserId();
        Circle circle = circleService.getCircleDetail(circleId, userId);
        return Result.success(circle);
    }

    @PostMapping("/{circleId}/join")
    public Result<CircleMember> joinCircle(
            @PathVariable Long circleId,
            @RequestParam(required = false) Long inviterId) {
        Long userId = userService.getCurrentUserId();
        CircleMember member = circleService.joinCircle(circleId, userId, inviterId);
        return Result.success(member);
    }

    @PostMapping("/{circleId}/leave")
    public Result<Void> leaveCircle(@PathVariable Long circleId) {
        Long userId = userService.getCurrentUserId();
        circleService.leaveCircle(circleId, userId);
        return Result.success();
    }

    @PostMapping("/{circleId}/members/{targetUserId}/approve")
    public Result<Void> approveJoinRequest(
            @PathVariable Long circleId,
            @PathVariable Long targetUserId,
            @RequestParam Boolean approve) {
        Long userId = userService.getCurrentUserId();
        circleService.approveJoinRequest(circleId, userId, targetUserId, approve);
        return Result.success();
    }

    @GetMapping("/{circleId}/members")
    public Result<Page<CircleMember>> getCircleMembers(
            @PathVariable Long circleId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Page<CircleMember> members = circleService.getCircleMembers(circleId, page, size);
        return Result.success(members);
    }

    @PostMapping("/{circleId}/members/{targetUserId}/role")
    public Result<Void> setMemberRole(
            @PathVariable Long circleId,
            @PathVariable Long targetUserId,
            @RequestParam Integer role) {
        Long userId = userService.getCurrentUserId();
        circleService.setMemberRole(circleId, userId, targetUserId, role);
        return Result.success();
    }

    @PostMapping("/{circleId}/members/{targetUserId}/remove")
    public Result<Void> removeMember(
            @PathVariable Long circleId,
            @PathVariable Long targetUserId) {
        Long userId = userService.getCurrentUserId();
        circleService.removeMember(circleId, userId, targetUserId);
        return Result.success();
    }

    @GetMapping("/{circleId}/topics")
    public Result<List<CircleTopic>> getCircleTopics(@PathVariable Long circleId) {
        List<CircleTopic> topics = circleService.getCircleTopics(circleId);
        return Result.success(topics);
    }

    @PostMapping("/{circleId}/topics")
    public Result<CircleTopic> createTopic(
            @PathVariable Long circleId,
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String icon,
            @RequestParam(required = false) String color) {
        Long userId = userService.getCurrentUserId();
        CircleTopic topic = circleService.createTopic(circleId, userId, name, description, icon, color);
        return Result.success(topic);
    }

    @PutMapping("/{circleId}/topics/{topicId}")
    public Result<Void> updateTopic(
            @PathVariable Long circleId,
            @PathVariable Long topicId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String icon,
            @RequestParam(required = false) String color) {
        Long userId = userService.getCurrentUserId();
        circleService.updateTopic(topicId, circleId, userId, name, description, icon, color);
        return Result.success();
    }

    @DeleteMapping("/{circleId}/topics/{topicId}")
    public Result<Void> deleteTopic(
            @PathVariable Long circleId,
            @PathVariable Long topicId) {
        Long userId = userService.getCurrentUserId();
        circleService.deleteTopic(topicId, circleId, userId);
        return Result.success();
    }

    @GetMapping("/{circleId}/posts")
    public Result<Page<CirclePost>> getPostList(
            @PathVariable Long circleId,
            @RequestParam(required = false) Long topicId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false, defaultValue = "createdAt") String orderBy) {
        Page<CirclePost> posts = circleService.getPostList(circleId, topicId, page, size, orderBy);
        return Result.success(posts);
    }

    @GetMapping("/{circleId}/posts/top")
    public Result<Page<CirclePost>> getTopPosts(@PathVariable Long circleId) {
        Page<CirclePost> posts = circleService.getTopPosts(circleId);
        return Result.success(posts);
    }

    @GetMapping("/{circleId}/posts/essence")
    public Result<Page<CirclePost>> getEssencePosts(
            @PathVariable Long circleId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<CirclePost> posts = circleService.getEssencePosts(circleId, page, size);
        return Result.success(posts);
    }

    @GetMapping("/posts/{postId}")
    public Result<CirclePost> getPostDetail(@PathVariable Long postId) {
        Long userId = userService.getCurrentUserId();
        circleService.viewPost(postId);
        CirclePost post = circleService.getPostDetail(postId, userId);
        return Result.success(post);
    }

    @PostMapping("/{circleId}/posts")
    public Result<CirclePost> createPost(
            @PathVariable Long circleId,
            @RequestParam(required = false) Long topicId,
            @RequestParam(required = false) String title,
            @RequestParam String content,
            @RequestParam(required = false) String images,
            @RequestParam(required = false) String attachments) {
        Long userId = userService.getCurrentUserId();
        CirclePost post = circleService.createPost(circleId, userId, topicId, title, content, images, attachments);
        return Result.success(post);
    }

    @DeleteMapping("/posts/{postId}")
    public Result<Void> deletePost(@PathVariable Long postId) {
        Long userId = userService.getCurrentUserId();
        circleService.deletePost(postId, userId);
        return Result.success();
    }

    @PostMapping("/{circleId}/posts/{postId}/toggle-top")
    public Result<Void> toggleTop(@PathVariable Long circleId, @PathVariable Long postId) {
        Long userId = userService.getCurrentUserId();
        circleService.toggleTop(circleId, userId, postId);
        return Result.success();
    }

    @PostMapping("/{circleId}/posts/{postId}/toggle-essence")
    public Result<Void> toggleEssence(@PathVariable Long circleId, @PathVariable Long postId) {
        Long userId = userService.getCurrentUserId();
        circleService.toggleEssence(circleId, userId, postId);
        return Result.success();
    }

    @PostMapping("/posts/{postId}/like")
    public Result<Boolean> toggleLikePost(@PathVariable Long postId) {
        Long userId = userService.getCurrentUserId();
        boolean liked = circleService.toggleLikePost(postId, userId);
        return Result.success(liked);
    }

    @GetMapping("/posts/{postId}/comments")
    public Result<Page<CirclePostComment>> getPostComments(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<CirclePostComment> comments = circleService.getPostComments(postId, page, size);
        return Result.success(comments);
    }

    @PostMapping("/posts/{postId}/comments")
    public Result<CirclePostComment> createComment(
            @PathVariable Long postId,
            @RequestParam String content,
            @RequestParam(required = false) Long parentId,
            @RequestParam(required = false) Long replyUserId) {
        Long userId = userService.getCurrentUserId();
        CirclePostComment comment = circleService.createComment(postId, userId, parentId, replyUserId, content);
        return Result.success(comment);
    }

    @DeleteMapping("/comments/{commentId}")
    public Result<Void> deleteComment(@PathVariable Long commentId) {
        Long userId = userService.getCurrentUserId();
        circleService.deleteComment(commentId, userId);
        return Result.success();
    }

    @GetMapping("/{circleId}/resources")
    public Result<Page<CircleResource>> getResourceList(
            @PathVariable Long circleId,
            @RequestParam(required = false) Long topicId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<CircleResource> resources = circleService.getResourceList(circleId, topicId, page, size);
        return Result.success(resources);
    }

    @PostMapping("/{circleId}/resources")
    public Result<CircleResource> uploadResource(
            @PathVariable Long circleId,
            @RequestParam(required = false) Long topicId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String description,
            @RequestParam String fileUrl,
            @RequestParam String fileName,
            @RequestParam Long fileSize,
            @RequestParam String fileType) {
        Long userId = userService.getCurrentUserId();
        CircleResource resource = circleService.uploadResource(circleId, userId, topicId, 
                title, description, fileUrl, fileName, fileSize, fileType);
        return Result.success(resource);
    }

    @DeleteMapping("/resources/{resourceId}")
    public Result<Void> deleteResource(@PathVariable Long resourceId) {
        Long userId = userService.getCurrentUserId();
        circleService.deleteResource(resourceId, userId);
        return Result.success();
    }

    @PostMapping("/resources/{resourceId}/download")
    public Result<Void> downloadResource(@PathVariable Long resourceId) {
        circleService.downloadResource(resourceId);
        return Result.success();
    }
}
