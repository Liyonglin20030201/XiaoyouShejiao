package com.xiaoyou.social.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyou.social.dto.PostDTO;
import com.xiaoyou.social.entity.Post;
import com.xiaoyou.social.entity.PostLike;
import com.xiaoyou.social.entity.UserProfile;
import com.xiaoyou.social.mapper.PostLikeMapper;
import com.xiaoyou.social.mapper.PostMapper;
import com.xiaoyou.social.mapper.UserProfileMapper;
import com.xiaoyou.social.service.PostService;
import com.xiaoyou.social.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    @Autowired
    private UserService userService;

    @Autowired
    private PostLikeMapper postLikeMapper;

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Autowired
    private com.xiaoyou.social.service.PointsService pointsService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Post createPost(PostDTO dto) {
        Long userId = userService.getCurrentUserId();
        Post post = BeanUtil.copyProperties(dto, Post.class);
        post.setUserId(userId);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setShareCount(0);
        post.setIsTop(0);
        post.setStatus(1);
        this.save(post);

        pointsService.handlePostCreated(userId, post.getId());

        return post;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePost(Long id) {
        Long userId = userService.getCurrentUserId();
        Post post = this.getById(id);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }
        if (!post.getUserId().equals(userId)) {
            throw new RuntimeException("无权限删除该帖子");
        }
        this.removeById(id);

        pointsService.handlePostDeleted(userId, id);
    }

    @Override
    public Page<Post> getFeed(Integer page, Integer size) {
        Long currentUserId = userService.getCurrentUserId();
        Page<Post> postPage = this.page(
            new Page<>(page, size),
            Wrappers.<Post>lambdaQuery()
                .eq(Post::getStatus, 1)
                .orderByDesc(Post::getIsTop)
                .orderByDesc(Post::getCreatedAt)
        );
        
        enrichPosts(postPage.getRecords(), currentUserId);
        return postPage;
    }

    @Override
    public Page<Post> getUserPosts(Long userId, Integer page, Integer size) {
        Long currentUserId = userService.getCurrentUserId();
        Page<Post> postPage = this.page(
            new Page<>(page, size),
            Wrappers.<Post>lambdaQuery()
                .eq(Post::getUserId, userId)
                .eq(Post::getStatus, 1)
                .orderByDesc(Post::getCreatedAt)
        );
        
        enrichPosts(postPage.getRecords(), currentUserId);
        return postPage;
    }

    @Override
    public Post getPostDetail(Long id) {
        Long currentUserId = userService.getCurrentUserId();
        Post post = this.getById(id);
        if (post != null) {
            enrichPost(post, currentUserId);
        }
        return post;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleLike(Long postId) {
        Long userId = userService.getCurrentUserId();
        
        PostLike exist = postLikeMapper.selectOne(
            Wrappers.<PostLike>lambdaQuery()
                .eq(PostLike::getPostId, postId)
                .eq(PostLike::getUserId, userId)
        );

        Post post = this.getById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }

        if (exist != null) {
            postLikeMapper.deleteById(exist.getId());
            post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
        } else {
            PostLike like = new PostLike();
            like.setPostId(postId);
            like.setUserId(userId);
            postLikeMapper.insert(like);
            post.setLikeCount(post.getLikeCount() + 1);
            pointsService.handleLikeAction(userId, postId, true);
        }
        
        this.updateById(post);
    }

    private void enrichPosts(List<Post> posts, Long currentUserId) {
        if (posts.isEmpty()) {
            return;
        }
        
        Set<Long> userIds = posts.stream().map(Post::getUserId).collect(Collectors.toSet());
        Set<Long> postIds = posts.stream().map(Post::getId).collect(Collectors.toSet());

        Map<Long, UserProfile> profileMap = userProfileMapper.selectList(
            Wrappers.<UserProfile>lambdaQuery()
                .in(UserProfile::getUserId, userIds)
        ).stream().collect(Collectors.toMap(UserProfile::getUserId, p -> p));

        Set<Long> likedPostIds = postLikeMapper.selectList(
            Wrappers.<PostLike>lambdaQuery()
                .eq(PostLike::getUserId, currentUserId)
                .in(PostLike::getPostId, postIds)
        ).stream().map(PostLike::getPostId).collect(Collectors.toSet());

        for (Post post : posts) {
            post.setUserProfile(profileMap.get(post.getUserId()));
            post.setIsLiked(likedPostIds.contains(post.getId()));
        }
    }

    private void enrichPost(Post post, Long currentUserId) {
        if (post == null) {
            return;
        }
        
        UserProfile profile = userProfileMapper.selectOne(
            Wrappers.<UserProfile>lambdaQuery()
                .eq(UserProfile::getUserId, post.getUserId())
        );
        post.setUserProfile(profile);

        PostLike like = postLikeMapper.selectOne(
            Wrappers.<PostLike>lambdaQuery()
                .eq(PostLike::getPostId, post.getId())
                .eq(PostLike::getUserId, currentUserId)
        );
        post.setIsLiked(like != null);
    }
}
