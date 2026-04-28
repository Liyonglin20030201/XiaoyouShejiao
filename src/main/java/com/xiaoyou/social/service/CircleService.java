package com.xiaoyou.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaoyou.social.entity.*;

import java.util.List;

public interface CircleService {
    Circle createCircle(Long userId, String name, String description, String category, 
                         String avatar, String coverImage, Integer isPrivate, Integer needReview);
    Circle updateCircle(Long circleId, Long userId, String name, String description, 
                        String avatar, String coverImage, String announcement);
    void disbandCircle(Long circleId, Long userId);
    
    Page<Circle> getCircleList(String category, String keyword, int page, int size);
    Circle getCircleDetail(Long circleId, Long userId);
    Page<Circle> getMyJoinedCircles(Long userId, int page, int size);
    Page<Circle> getMyCreatedCircles(Long userId, int page, int size);
    
    CircleMember joinCircle(Long circleId, Long userId, Long inviterId);
    void approveJoinRequest(Long circleId, Long userId, Long targetUserId, boolean approve);
    void leaveCircle(Long circleId, Long userId);
    CircleMember getMemberInfo(Long circleId, Long userId);
    Page<CircleMember> getCircleMembers(Long circleId, int page, int size);
    void setMemberRole(Long circleId, Long operatorId, Long targetUserId, Integer role);
    void removeMember(Long circleId, Long operatorId, Long targetUserId);
    
    CirclePost createPost(Long circleId, Long userId, Long topicId, String title, 
                          String content, String images, String attachments);
    void deletePost(Long postId, Long userId);
    Page<CirclePost> getPostList(Long circleId, Long topicId, int page, int size, 
                                  String orderBy);
    Page<CirclePost> getEssencePosts(Long circleId, int page, int size);
    Page<CirclePost> getTopPosts(Long circleId);
    CirclePost getPostDetail(Long postId, Long userId);
    void toggleTop(Long circleId, Long operatorId, Long postId);
    void toggleEssence(Long circleId, Long operatorId, Long postId);
    void viewPost(Long postId);
    boolean toggleLikePost(Long postId, Long userId);
    
    CircleTopic createTopic(Long circleId, Long userId, String name, String description,
                             String icon, String color);
    List<CircleTopic> getCircleTopics(Long circleId);
    void updateTopic(Long topicId, Long circleId, Long userId, String name, String description,
                      String icon, String color);
    void deleteTopic(Long topicId, Long circleId, Long userId);
    
    CircleResource uploadResource(Long circleId, Long userId, Long topicId, String title,
                                   String description, String fileUrl, String fileName, 
                                   Long fileSize, String fileType);
    Page<CircleResource> getResourceList(Long circleId, Long topicId, int page, int size);
    void deleteResource(Long resourceId, Long userId);
    void downloadResource(Long resourceId);
    
    CirclePostComment createComment(Long postId, Long userId, Long parentId, 
                                     Long replyUserId, String content);
    void deleteComment(Long commentId, Long userId);
    Page<CirclePostComment> getPostComments(Long postId, int page, int size);
}
