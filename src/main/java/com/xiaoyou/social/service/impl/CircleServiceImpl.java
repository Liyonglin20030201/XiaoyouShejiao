package com.xiaoyou.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaoyou.social.entity.*;
import com.xiaoyou.social.mapper.*;
import com.xiaoyou.social.service.CircleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CircleServiceImpl implements CircleService {

    @Autowired
    private CircleMapper circleMapper;

    @Autowired
    private CircleMemberMapper circleMemberMapper;

    @Autowired
    private CirclePostMapper circlePostMapper;

    @Autowired
    private CircleTopicMapper circleTopicMapper;

    @Autowired
    private CircleResourceMapper circleResourceMapper;

    @Autowired
    private CirclePostCommentMapper circlePostCommentMapper;

    @Autowired
    private CirclePostLikeMapper circlePostLikeMapper;

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Circle createCircle(Long userId, String name, String description, String category,
                                String avatar, String coverImage, Integer isPrivate, Integer needReview) {
        Circle circle = new Circle();
        circle.setName(name);
        circle.setDescription(description);
        circle.setCategory(category != null ? category : "兴趣");
        circle.setAvatar(avatar);
        circle.setCoverImage(coverImage);
        circle.setOwnerId(userId);
        circle.setMemberCount(1);
        circle.setPostCount(0);
        circle.setIsPrivate(isPrivate != null ? isPrivate : 0);
        circle.setNeedReview(needReview != null ? needReview : 0);
        circle.setStatus(1);
        circleMapper.insert(circle);

        CircleMember owner = new CircleMember();
        owner.setCircleId(circle.getId());
        owner.setUserId(userId);
        owner.setRole(2);
        owner.setStatus(1);
        circleMemberMapper.insert(owner);

        return circle;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Circle updateCircle(Long circleId, Long userId, String name, String description,
                                String avatar, String coverImage, String announcement) {
        Circle circle = circleMapper.selectById(circleId);
        if (circle == null) {
            throw new RuntimeException("圈子不存在");
        }
        if (!circle.getOwnerId().equals(userId)) {
            CircleMember member = circleMemberMapper.selectOne(
                Wrappers.<CircleMember>lambdaQuery()
                    .eq(CircleMember::getCircleId, circleId)
                    .eq(CircleMember::getUserId, userId)
            );
            if (member == null || member.getRole() < 1) {
                throw new RuntimeException("无权限修改圈子信息");
            }
        }

        if (name != null) circle.setName(name);
        if (description != null) circle.setDescription(description);
        if (avatar != null) circle.setAvatar(avatar);
        if (coverImage != null) circle.setCoverImage(coverImage);
        if (announcement != null) circle.setAnnouncement(announcement);

        circleMapper.updateById(circle);
        return circle;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disbandCircle(Long circleId, Long userId) {
        Circle circle = circleMapper.selectById(circleId);
        if (circle == null) {
            throw new RuntimeException("圈子不存在");
        }
        if (!circle.getOwnerId().equals(userId)) {
            throw new RuntimeException("只有圈主可以解散圈子");
        }

        circleMapper.deleteById(circleId);

        circleMemberMapper.delete(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
        );

        circlePostMapper.delete(
            Wrappers.<CirclePost>lambdaQuery()
                .eq(CirclePost::getCircleId, circleId)
        );

        circleTopicMapper.delete(
            Wrappers.<CircleTopic>lambdaQuery()
                .eq(CircleTopic::getCircleId, circleId)
        );

        circleResourceMapper.delete(
            Wrappers.<CircleResource>lambdaQuery()
                .eq(CircleResource::getCircleId, circleId)
        );
    }

    @Override
    public Page<Circle> getCircleList(String category, String keyword, int page, int size) {
        Page<Circle> pageParam = new Page<>(page, size);

        Page<Circle> result = circleMapper.selectPage(pageParam,
            Wrappers.<Circle>lambdaQuery()
                .eq(Circle::getStatus, 1)
                .eq(StringUtils.hasText(category), Circle::getCategory, category)
                .like(StringUtils.hasText(keyword), Circle::getName, keyword)
                .orderByDesc(Circle::getCreatedAt)
        );

        for (Circle circle : result.getRecords()) {
            UserProfile profile = userProfileMapper.selectOne(
                Wrappers.<UserProfile>lambdaQuery()
                    .eq(UserProfile::getUserId, circle.getOwnerId())
            );
            circle.setOwnerProfile(profile);
        }

        return result;
    }

    @Override
    public Circle getCircleDetail(Long circleId, Long userId) {
        Circle circle = circleMapper.selectById(circleId);
        if (circle == null || circle.getStatus() != 1) {
            throw new RuntimeException("圈子不存在或已被删除");
        }

        UserProfile profile = userProfileMapper.selectOne(
            Wrappers.<UserProfile>lambdaQuery()
                .eq(UserProfile::getUserId, circle.getOwnerId())
        );
        circle.setOwnerProfile(profile);

        if (userId != null) {
            CircleMember member = circleMemberMapper.selectOne(
                Wrappers.<CircleMember>lambdaQuery()
                    .eq(CircleMember::getCircleId, circleId)
                    .eq(CircleMember::getUserId, userId)
            );
            circle.setMyMemberInfo(member);
            circle.setIsJoined(member != null && member.getStatus() == 1);
        }

        return circle;
    }

    @Override
    public Page<Circle> getMyJoinedCircles(Long userId, int page, int size) {
        Page<CircleMember> memberPage = circleMemberMapper.selectPage(
            new Page<>(page, size),
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getUserId, userId)
                .eq(CircleMember::getStatus, 1)
                .orderByDesc(CircleMember::getJoinedAt)
        );

        List<Long> circleIds = memberPage.getRecords().stream()
            .map(CircleMember::getCircleId)
            .collect(java.util.stream.Collectors.toList());

        Page<Circle> result = new Page<>(page, size, memberPage.getTotal());

        if (!circleIds.isEmpty()) {
            List<Circle> circles = circleMapper.selectBatchIds(circleIds);
            for (Circle circle : circles) {
                CircleMember member = memberPage.getRecords().stream()
                    .filter(m -> m.getCircleId().equals(circle.getId()))
                    .findFirst().orElse(null);
                circle.setMyMemberInfo(member);

                UserProfile profile = userProfileMapper.selectOne(
                    Wrappers.<UserProfile>lambdaQuery()
                        .eq(UserProfile::getUserId, circle.getOwnerId())
                );
                circle.setOwnerProfile(profile);
            }
            result.setRecords(circles);
        }

        return result;
    }

    @Override
    public Page<Circle> getMyCreatedCircles(Long userId, int page, int size) {
        Page<Circle> result = circleMapper.selectPage(
            new Page<>(page, size),
            Wrappers.<Circle>lambdaQuery()
                .eq(Circle::getOwnerId, userId)
                .eq(Circle::getStatus, 1)
                .orderByDesc(Circle::getCreatedAt)
        );

        for (Circle circle : result.getRecords()) {
            UserProfile profile = userProfileMapper.selectOne(
                Wrappers.<UserProfile>lambdaQuery()
                    .eq(UserProfile::getUserId, circle.getOwnerId())
            );
            circle.setOwnerProfile(profile);

            CircleMember member = circleMemberMapper.selectOne(
                Wrappers.<CircleMember>lambdaQuery()
                    .eq(CircleMember::getCircleId, circle.getId())
                    .eq(CircleMember::getUserId, userId)
            );
            circle.setMyMemberInfo(member);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CircleMember joinCircle(Long circleId, Long userId, Long inviterId) {
        Circle circle = circleMapper.selectById(circleId);
        if (circle == null || circle.getStatus() != 1) {
            throw new RuntimeException("圈子不存在");
        }

        CircleMember existing = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
                .eq(CircleMember::getUserId, userId)
        );

        if (existing != null) {
            if (existing.getStatus() == 1) {
                throw new RuntimeException("您已加入该圈子");
            } else if (existing.getStatus() == 0) {
                throw new RuntimeException("您的加入申请正在审核中");
            }
        }

        CircleMember member = new CircleMember();
        member.setCircleId(circleId);
        member.setUserId(userId);
        member.setRole(0);
        member.setInviterId(inviterId);

        if (circle.getNeedReview() == 1) {
            member.setStatus(0);
        } else {
            member.setStatus(1);
            circle.setMemberCount(circle.getMemberCount() + 1);
            circleMapper.updateById(circle);
        }

        circleMemberMapper.insert(member);
        return member;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveJoinRequest(Long circleId, Long userId, Long targetUserId, boolean approve) {
        Circle circle = circleMapper.selectById(circleId);
        if (circle == null) {
            throw new RuntimeException("圈子不存在");
        }

        CircleMember operator = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
                .eq(CircleMember::getUserId, userId)
        );

        if (operator == null || operator.getRole() < 1) {
            throw new RuntimeException("无权限审核申请");
        }

        CircleMember target = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
                .eq(CircleMember::getUserId, targetUserId)
        );

        if (target == null || target.getStatus() != 0) {
            throw new RuntimeException("无效的申请");
        }

        if (approve) {
            target.setStatus(1);
            circleMemberMapper.updateById(target);
            circle.setMemberCount(circle.getMemberCount() + 1);
            circleMapper.updateById(circle);
        } else {
            circleMemberMapper.deleteById(target.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void leaveCircle(Long circleId, Long userId) {
        Circle circle = circleMapper.selectById(circleId);
        if (circle == null) {
            throw new RuntimeException("圈子不存在");
        }

        if (circle.getOwnerId().equals(userId)) {
            throw new RuntimeException("圈主不能退出圈子，请先解散或转让圈子");
        }

        CircleMember member = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
                .eq(CircleMember::getUserId, userId)
        );

        if (member == null || member.getStatus() != 1) {
            throw new RuntimeException("您未加入该圈子");
        }

        circleMemberMapper.deleteById(member.getId());
        circle.setMemberCount(Math.max(0, circle.getMemberCount() - 1));
        circleMapper.updateById(circle);
    }

    @Override
    public CircleMember getMemberInfo(Long circleId, Long userId) {
        return circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
                .eq(CircleMember::getUserId, userId)
        );
    }

    @Override
    public Page<CircleMember> getCircleMembers(Long circleId, int page, int size) {
        Page<CircleMember> result = circleMemberMapper.selectPage(
            new Page<>(page, size),
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
                .eq(CircleMember::getStatus, 1)
                .orderByDesc(CircleMember::getRole)
                .orderByAsc(CircleMember::getJoinedAt)
        );

        for (CircleMember member : result.getRecords()) {
            UserProfile profile = userProfileMapper.selectOne(
                Wrappers.<UserProfile>lambdaQuery()
                    .eq(UserProfile::getUserId, member.getUserId())
            );
            member.setUserProfile(profile);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setMemberRole(Long circleId, Long operatorId, Long targetUserId, Integer role) {
        Circle circle = circleMapper.selectById(circleId);
        if (circle == null) {
            throw new RuntimeException("圈子不存在");
        }

        CircleMember operator = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
                .eq(CircleMember::getUserId, operatorId)
        );

        if (operator == null || operator.getRole() < 2) {
            throw new RuntimeException("无权限设置成员角色");
        }

        if (operator.getRole() == 1 && role == 2) {
            throw new RuntimeException("管理员不能设置圈主角色");
        }

        CircleMember target = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
                .eq(CircleMember::getUserId, targetUserId)
        );

        if (target == null || target.getStatus() != 1) {
            throw new RuntimeException("成员不存在");
        }

        target.setRole(role);
        circleMemberMapper.updateById(target);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMember(Long circleId, Long operatorId, Long targetUserId) {
        Circle circle = circleMapper.selectById(circleId);
        if (circle == null) {
            throw new RuntimeException("圈子不存在");
        }

        CircleMember operator = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
                .eq(CircleMember::getUserId, operatorId)
        );

        if (operator == null || operator.getRole() < 1) {
            throw new RuntimeException("无权限移除成员");
        }

        CircleMember target = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
                .eq(CircleMember::getUserId, targetUserId)
        );

        if (target == null || target.getStatus() != 1) {
            throw new RuntimeException("成员不存在");
        }

        if (target.getRole() >= operator.getRole()) {
            throw new RuntimeException("无法移除相同或更高角色的成员");
        }

        circleMemberMapper.deleteById(target.getId());
        circle.setMemberCount(Math.max(0, circle.getMemberCount() - 1));
        circleMapper.updateById(circle);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CirclePost createPost(Long circleId, Long userId, Long topicId, String title,
                                  String content, String images, String attachments) {
        CircleMember member = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
                .eq(CircleMember::getUserId, userId)
                .eq(CircleMember::getStatus, 1)
        );

        if (member == null) {
            throw new RuntimeException("您不是圈成员，无法发布帖子");
        }

        Circle circle = circleMapper.selectById(circleId);

        CirclePost post = new CirclePost();
        post.setCircleId(circleId);
        post.setUserId(userId);
        post.setTopicId(topicId);
        post.setTitle(title);
        post.setContent(content);
        post.setImages(images);
        post.setAttachments(attachments);
        post.setIsTop(0);
        post.setIsEssence(0);
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setStatus(1);
        circlePostMapper.insert(post);

        circle.setPostCount(circle.getPostCount() + 1);
        circleMapper.updateById(circle);

        if (topicId != null) {
            CircleTopic topic = circleTopicMapper.selectById(topicId);
            if (topic != null) {
                topic.setPostCount(topic.getPostCount() + 1);
                circleTopicMapper.updateById(topic);
            }
        }

        return post;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePost(Long postId, Long userId) {
        CirclePost post = circlePostMapper.selectById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }

        CircleMember member = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, post.getCircleId())
                .eq(CircleMember::getUserId, userId)
        );

        if (!post.getUserId().equals(userId)) {
            if (member == null || member.getRole() < 1) {
                throw new RuntimeException("无权限删除此帖子");
            }
        }

        circlePostMapper.deleteById(postId);

        Circle circle = circleMapper.selectById(post.getCircleId());
        circle.setPostCount(Math.max(0, circle.getPostCount() - 1));
        circleMapper.updateById(circle);
    }

    @Override
    public Page<CirclePost> getPostList(Long circleId, Long topicId, int page, int size,
                                          String orderBy) {
        Page<CirclePost> pageParam = new Page<>(page, size);

        Page<CirclePost> result = circlePostMapper.selectPage(pageParam,
            Wrappers.<CirclePost>lambdaQuery()
                .eq(CirclePost::getCircleId, circleId)
                .eq(CirclePost::getStatus, 1)
                .eq(topicId != null, CirclePost::getTopicId, topicId)
                .orderByDesc(CirclePost::getIsTop)
                .orderByDesc("createdAt".equals(orderBy) ? CirclePost::getCreatedAt : CirclePost::getViewCount)
        );

        for (CirclePost post : result.getRecords()) {
            UserProfile profile = userProfileMapper.selectOne(
                Wrappers.<UserProfile>lambdaQuery()
                    .eq(UserProfile::getUserId, post.getUserId())
            );
            post.setAuthorProfile(profile);
        }

        return result;
    }

    @Override
    public Page<CirclePost> getEssencePosts(Long circleId, int page, int size) {
        Page<CirclePost> result = circlePostMapper.selectPage(
            new Page<>(page, size),
            Wrappers.<CirclePost>lambdaQuery()
                .eq(CirclePost::getCircleId, circleId)
                .eq(CirclePost::getIsEssence, 1)
                .eq(CirclePost::getStatus, 1)
                .orderByDesc(CirclePost::getCreatedAt)
        );

        for (CirclePost post : result.getRecords()) {
            UserProfile profile = userProfileMapper.selectOne(
                Wrappers.<UserProfile>lambdaQuery()
                    .eq(UserProfile::getUserId, post.getUserId())
            );
            post.setAuthorProfile(profile);
        }

        return result;
    }

    @Override
    public Page<CirclePost> getTopPosts(Long circleId) {
        List<CirclePost> posts = circlePostMapper.selectList(
            Wrappers.<CirclePost>lambdaQuery()
                .eq(CirclePost::getCircleId, circleId)
                .eq(CirclePost::getIsTop, 1)
                .eq(CirclePost::getStatus, 1)
                .orderByDesc(CirclePost::getCreatedAt)
        );

        for (CirclePost post : posts) {
            UserProfile profile = userProfileMapper.selectOne(
                Wrappers.<UserProfile>lambdaQuery()
                    .eq(UserProfile::getUserId, post.getUserId())
            );
            post.setAuthorProfile(profile);
        }

        Page<CirclePost> result = new Page<>(1, 10, posts.size());
        result.setRecords(posts);
        return result;
    }

    @Override
    public CirclePost getPostDetail(Long postId, Long userId) {
        CirclePost post = circlePostMapper.selectById(postId);
        if (post == null || post.getStatus() != 1) {
            throw new RuntimeException("帖子不存在");
        }

        UserProfile profile = userProfileMapper.selectOne(
            Wrappers.<UserProfile>lambdaQuery()
                .eq(UserProfile::getUserId, post.getUserId())
        );
        post.setAuthorProfile(profile);

        if (userId != null) {
            CirclePostLike like = circlePostLikeMapper.selectOne(
                Wrappers.<CirclePostLike>lambdaQuery()
                    .eq(CirclePostLike::getPostId, postId)
                    .eq(CirclePostLike::getUserId, userId)
            );
            post.setIsLiked(like != null);
        }

        return post;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleTop(Long circleId, Long operatorId, Long postId) {
        CircleMember member = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
                .eq(CircleMember::getUserId, operatorId)
        );

        if (member == null || member.getRole() < 1) {
            throw new RuntimeException("无权限置顶帖子");
        }

        CirclePost post = circlePostMapper.selectById(postId);
        post.setIsTop(post.getIsTop() == 1 ? 0 : 1);
        circlePostMapper.updateById(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleEssence(Long circleId, Long operatorId, Long postId) {
        CircleMember member = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
                .eq(CircleMember::getUserId, operatorId)
        );

        if (member == null || member.getRole() < 1) {
            throw new RuntimeException("无权限设置精华帖");
        }

        CirclePost post = circlePostMapper.selectById(postId);
        post.setIsEssence(post.getIsEssence() == 1 ? 0 : 1);
        circlePostMapper.updateById(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void viewPost(Long postId) {
        CirclePost post = circlePostMapper.selectById(postId);
        if (post != null) {
            post.setViewCount(post.getViewCount() + 1);
            circlePostMapper.updateById(post);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleLikePost(Long postId, Long userId) {
        CirclePostLike existing = circlePostLikeMapper.selectOne(
            Wrappers.<CirclePostLike>lambdaQuery()
                .eq(CirclePostLike::getPostId, postId)
                .eq(CirclePostLike::getUserId, userId)
        );

        CirclePost post = circlePostMapper.selectById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }

        if (existing != null) {
            circlePostLikeMapper.deleteById(existing.getId());
            post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
            circlePostMapper.updateById(post);
            return false;
        } else {
            CirclePostLike like = new CirclePostLike();
            like.setPostId(postId);
            like.setUserId(userId);
            circlePostLikeMapper.insert(like);
            post.setLikeCount(post.getLikeCount() + 1);
            circlePostMapper.updateById(post);
            return true;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CircleTopic createTopic(Long circleId, Long userId, String name, String description,
                                     String icon, String color) {
        CircleMember member = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
                .eq(CircleMember::getUserId, userId)
        );

        if (member == null || member.getRole() < 1) {
            throw new RuntimeException("无权限创建话题");
        }

        CircleTopic topic = new CircleTopic();
        topic.setCircleId(circleId);
        topic.setName(name);
        topic.setDescription(description);
        topic.setIcon(icon);
        topic.setColor(color != null ? color : "#409eff");
        topic.setCreatorId(userId);
        topic.setPostCount(0);
        topic.setSort(0);
        topic.setStatus(1);
        circleTopicMapper.insert(topic);

        return topic;
    }

    @Override
    public List<CircleTopic> getCircleTopics(Long circleId) {
        return circleTopicMapper.selectList(
            Wrappers.<CircleTopic>lambdaQuery()
                .eq(CircleTopic::getCircleId, circleId)
                .eq(CircleTopic::getStatus, 1)
                .orderByAsc(CircleTopic::getSort)
                .orderByAsc(CircleTopic::getId)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTopic(Long topicId, Long circleId, Long userId, String name, String description,
                              String icon, String color) {
        CircleTopic topic = circleTopicMapper.selectById(topicId);
        if (topic == null) {
            throw new RuntimeException("话题不存在");
        }

        CircleMember member = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
                .eq(CircleMember::getUserId, userId)
        );

        if (member == null || member.getRole() < 1) {
            throw new RuntimeException("无权限修改话题");
        }

        if (name != null) topic.setName(name);
        if (description != null) topic.setDescription(description);
        if (icon != null) topic.setIcon(icon);
        if (color != null) topic.setColor(color);

        circleTopicMapper.updateById(topic);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTopic(Long topicId, Long circleId, Long userId) {
        CircleTopic topic = circleTopicMapper.selectById(topicId);
        if (topic == null) {
            throw new RuntimeException("话题不存在");
        }

        CircleMember member = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
                .eq(CircleMember::getUserId, userId)
        );

        if (member == null || member.getRole() < 1) {
            throw new RuntimeException("无权限删除话题");
        }

        circleTopicMapper.deleteById(topicId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CircleResource uploadResource(Long circleId, Long userId, Long topicId, String title,
                                          String description, String fileUrl, String fileName,
                                          Long fileSize, String fileType) {
        CircleMember member = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, circleId)
                .eq(CircleMember::getUserId, userId)
                .eq(CircleMember::getStatus, 1)
        );

        if (member == null) {
            throw new RuntimeException("您不是圈成员，无法上传资源");
        }

        CircleResource resource = new CircleResource();
        resource.setCircleId(circleId);
        resource.setUserId(userId);
        resource.setTopicId(topicId);
        resource.setTitle(title);
        resource.setDescription(description);
        resource.setFileUrl(fileUrl);
        resource.setFileName(fileName);
        resource.setFileSize(fileSize);
        resource.setFileType(fileType);
        resource.setDownloadCount(0);
        resource.setStatus(1);
        circleResourceMapper.insert(resource);

        return resource;
    }

    @Override
    public Page<CircleResource> getResourceList(Long circleId, Long topicId, int page, int size) {
        Page<CircleResource> result = circleResourceMapper.selectPage(
            new Page<>(page, size),
            Wrappers.<CircleResource>lambdaQuery()
                .eq(CircleResource::getCircleId, circleId)
                .eq(topicId != null, CircleResource::getTopicId, topicId)
                .eq(CircleResource::getStatus, 1)
                .orderByDesc(CircleResource::getCreatedAt)
        );

        for (CircleResource resource : result.getRecords()) {
            UserProfile profile = userProfileMapper.selectOne(
                Wrappers.<UserProfile>lambdaQuery()
                    .eq(UserProfile::getUserId, resource.getUserId())
            );
            resource.setUploaderProfile(profile);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteResource(Long resourceId, Long userId) {
        CircleResource resource = circleResourceMapper.selectById(resourceId);
        if (resource == null) {
            throw new RuntimeException("资源不存在");
        }

        CircleMember member = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, resource.getCircleId())
                .eq(CircleMember::getUserId, userId)
        );

        if (!resource.getUserId().equals(userId)) {
            if (member == null || member.getRole() < 1) {
                throw new RuntimeException("无权限删除此资源");
            }
        }

        circleResourceMapper.deleteById(resourceId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void downloadResource(Long resourceId) {
        CircleResource resource = circleResourceMapper.selectById(resourceId);
        if (resource != null) {
            resource.setDownloadCount(resource.getDownloadCount() + 1);
            circleResourceMapper.updateById(resource);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CirclePostComment createComment(Long postId, Long userId, Long parentId,
                                             Long replyUserId, String content) {
        CirclePost post = circlePostMapper.selectById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }

        CircleMember member = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, post.getCircleId())
                .eq(CircleMember::getUserId, userId)
                .eq(CircleMember::getStatus, 1)
        );

        if (member == null) {
            throw new RuntimeException("您不是圈成员，无法评论");
        }

        CirclePostComment comment = new CirclePostComment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setParentId(parentId);
        comment.setReplyUserId(replyUserId);
        comment.setContent(content);
        comment.setLikeCount(0);
        comment.setStatus(1);
        circlePostCommentMapper.insert(comment);

        post.setCommentCount(post.getCommentCount() + 1);
        circlePostMapper.updateById(post);

        return comment;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long commentId, Long userId) {
        CirclePostComment comment = circlePostCommentMapper.selectById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }

        CirclePost post = circlePostMapper.selectById(comment.getPostId());
        if (post == null) {
            circlePostCommentMapper.deleteById(commentId);
            return;
        }

        CircleMember member = circleMemberMapper.selectOne(
            Wrappers.<CircleMember>lambdaQuery()
                .eq(CircleMember::getCircleId, post.getCircleId())
                .eq(CircleMember::getUserId, userId)
        );

        if (!comment.getUserId().equals(userId)) {
            if (member == null || member.getRole() < 1) {
                throw new RuntimeException("无权限删除此评论");
            }
        }

        circlePostCommentMapper.deleteById(commentId);
        post.setCommentCount(Math.max(0, post.getCommentCount() - 1));
        circlePostMapper.updateById(post);
    }

    @Override
    public Page<CirclePostComment> getPostComments(Long postId, int page, int size) {
        Page<CirclePostComment> result = circlePostCommentMapper.selectPage(
            new Page<>(page, size),
            Wrappers.<CirclePostComment>lambdaQuery()
                .eq(CirclePostComment::getPostId, postId)
                .eq(CirclePostComment::getStatus, 1)
                .isNull(CirclePostComment::getParentId)
                .orderByDesc(CirclePostComment::getCreatedAt)
        );

        for (CirclePostComment comment : result.getRecords()) {
            UserProfile profile = userProfileMapper.selectOne(
                Wrappers.<UserProfile>lambdaQuery()
                    .eq(UserProfile::getUserId, comment.getUserId())
            );
            comment.setAuthorProfile(profile);

            if (comment.getReplyUserId() != null) {
                UserProfile replyProfile = userProfileMapper.selectOne(
                    Wrappers.<UserProfile>lambdaQuery()
                        .eq(UserProfile::getUserId, comment.getReplyUserId())
                );
                comment.setReplyUserProfile(replyProfile);
            }
        }

        return result;
    }
}
