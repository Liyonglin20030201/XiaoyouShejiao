package com.xiaoyou.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyou.social.entity.Post;
import com.xiaoyou.social.entity.PostComment;
import com.xiaoyou.social.entity.UserProfile;
import com.xiaoyou.social.mapper.PostCommentMapper;
import com.xiaoyou.social.mapper.PostMapper;
import com.xiaoyou.social.mapper.UserProfileMapper;
import com.xiaoyou.social.service.PostCommentService;
import com.xiaoyou.social.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PostCommentServiceImpl extends ServiceImpl<PostCommentMapper, PostComment> 
    implements PostCommentService {

    @Autowired
    private UserService userService;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Autowired
    private com.xiaoyou.social.service.PointsService pointsService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostComment addComment(Long postId, Long parentId, Long replyToId, String content) {
        Long userId = userService.getCurrentUserId();
        
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }

        PostComment comment = new PostComment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setParentId(parentId != null ? parentId : 0L);
        comment.setReplyToId(replyToId != null ? replyToId : 0L);
        comment.setContent(content);
        comment.setLikeCount(0);
        comment.setStatus(1);
        this.save(comment);

        post.setCommentCount(post.getCommentCount() + 1);
        postMapper.updateById(post);

        pointsService.handleCommentCreated(userId, comment.getId());

        return comment;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long id) {
        Long userId = userService.getCurrentUserId();
        PostComment comment = this.getById(id);
        
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("无权限删除该评论");
        }

        this.removeById(id);

        Post post = postMapper.selectById(comment.getPostId());
        if (post != null) {
            post.setCommentCount(Math.max(0, post.getCommentCount() - 1));
            postMapper.updateById(post);
        }

        pointsService.handleCommentDeleted(userId, id);
    }

    @Override
    public Page<PostComment> getComments(Long postId, Integer page, Integer size) {
        Page<PostComment> commentPage = this.page(
            new Page<>(page, size),
            Wrappers.<PostComment>lambdaQuery()
                .eq(PostComment::getPostId, postId)
                .eq(PostComment::getParentId, 0)
                .eq(PostComment::getStatus, 1)
                .orderByAsc(PostComment::getCreatedAt)
        );

        enrichComments(commentPage.getRecords());
        return commentPage;
    }

    private void enrichComments(List<PostComment> comments) {
        if (comments.isEmpty()) {
            return;
        }
        
        Set<Long> userIds = comments.stream()
            .map(PostComment::getUserId)
            .collect(Collectors.toSet());
        
        Set<Long> replyToIds = comments.stream()
            .filter(c -> c.getReplyToId() != null && c.getReplyToId() > 0)
            .map(PostComment::getReplyToId)
            .collect(Collectors.toSet());

        Map<Long, UserProfile> profileMap = userProfileMapper.selectList(
            Wrappers.<UserProfile>lambdaQuery()
                .in(UserProfile::getUserId, userIds)
        ).stream().collect(Collectors.toMap(UserProfile::getUserId, p -> p));

        if (!replyToIds.isEmpty()) {
            List<PostComment> replyToComments = this.listByIds(replyToIds);
            Set<Long> replyToUserIds = replyToComments.stream()
                .map(PostComment::getUserId)
                .collect(Collectors.toSet());
            
            List<UserProfile> replyToProfiles = userProfileMapper.selectList(
                Wrappers.<UserProfile>lambdaQuery()
                    .in(UserProfile::getUserId, replyToUserIds)
            );
            Map<Long, UserProfile> replyToProfileMap = replyToProfiles.stream()
                .collect(Collectors.toMap(UserProfile::getUserId, p -> p));
            
            Map<Long, PostComment> replyToCommentMap = replyToComments.stream()
                .collect(Collectors.toMap(PostComment::getId, c -> c));

            for (PostComment comment : comments) {
                comment.setUserProfile(profileMap.get(comment.getUserId()));
                if (comment.getReplyToId() != null && comment.getReplyToId() > 0) {
                    PostComment replyTo = replyToCommentMap.get(comment.getReplyToId());
                    if (replyTo != null) {
                        comment.setReplyToUserProfile(replyToProfileMap.get(replyTo.getUserId()));
                    }
                }
            }
        } else {
            for (PostComment comment : comments) {
                comment.setUserProfile(profileMap.get(comment.getUserId()));
            }
        }
    }
}
