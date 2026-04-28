package com.xiaoyou.social.service.impl;

import co.elastic.clients.elasticsearch._types.query_dsl.MultiMatchQuery;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xiaoyou.social.entity.Post;
import com.xiaoyou.social.entity.PostDocument;
import com.xiaoyou.social.entity.User;
import com.xiaoyou.social.entity.UserDocument;
import com.xiaoyou.social.entity.UserProfile;
import com.xiaoyou.social.mapper.PostMapper;
import com.xiaoyou.social.mapper.UserMapper;
import com.xiaoyou.social.mapper.UserProfileMapper;
import com.xiaoyou.social.repository.PostDocumentRepository;
import com.xiaoyou.social.repository.UserDocumentRepository;
import com.xiaoyou.social.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SearchServiceImpl implements SearchService {

    @Autowired
    private UserDocumentRepository userDocumentRepository;

    @Autowired
    private PostDocumentRepository postDocumentRepository;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Autowired
    private PostMapper postMapper;

    @Override
    public Page<UserDocument> searchUsers(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return userDocumentRepository.findAll(pageable);
        }

        Criteria criteria = new Criteria();
        criteria.or(
            Criteria.where("realName").contains(keyword),
            Criteria.where("username").contains(keyword),
            Criteria.where("major").contains(keyword),
            Criteria.where("department").contains(keyword),
            Criteria.where("company").contains(keyword),
            Criteria.where("position").contains(keyword),
            Criteria.where("bio").contains(keyword)
        );

        Query query = new CriteriaQuery(criteria, pageable);
        SearchHits<UserDocument> searchHits = elasticsearchOperations.search(query, UserDocument.class);
        
        List<UserDocument> users = searchHits.stream()
            .map(SearchHit::getContent)
            .collect(Collectors.toList());

        return new org.springframework.data.domain.PageImpl<>(users, pageable, searchHits.getTotalHits());
    }

    @Override
    public Page<PostDocument> searchPosts(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return postDocumentRepository.findAll(pageable);
        }

        Criteria criteria = new Criteria("content").contains(keyword);
        criteria.or(Criteria.where("locationName").contains(keyword));

        Query query = new CriteriaQuery(criteria, pageable);
        SearchHits<PostDocument> searchHits = elasticsearchOperations.search(query, PostDocument.class);
        
        List<PostDocument> posts = searchHits.stream()
            .map(SearchHit::getContent)
            .collect(Collectors.toList());

        return new org.springframework.data.domain.PageImpl<>(posts, pageable, searchHits.getTotalHits());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void indexUser(UserDocument userDocument) {
        userDocumentRepository.save(userDocument);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void indexPost(PostDocument postDocument) {
        postDocumentRepository.save(postDocument);
    }

    @Override
    public void deleteUserFromIndex(Long userId) {
        userDocumentRepository.deleteById(userId);
    }

    @Override
    public void deletePostFromIndex(Long postId) {
        postDocumentRepository.deleteById(postId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reindexAllUsers() {
        List<User> users = userMapper.selectList(
            Wrappers.<User>lambdaQuery()
                .eq(User::getStatus, 1)
        );

        for (User user : users) {
            UserProfile profile = userProfileMapper.selectOne(
                Wrappers.<UserProfile>lambdaQuery()
                    .eq(UserProfile::getUserId, user.getId())
            );

            if (profile != null) {
                UserDocument document = new UserDocument();
                document.setId(profile.getId());
                document.setUserId(profile.getUserId());
                document.setRealName(profile.getRealName());
                document.setUsername(user.getUsername());
                document.setMajor(profile.getMajor());
                document.setDepartment(profile.getDepartment());
                document.setGraduateYear(profile.getGraduateYear());
                document.setCurrentCity(profile.getCurrentCity());
                document.setCompany(profile.getCompany());
                document.setPosition(profile.getPosition());
                document.setBio(profile.getBio());
                document.setAvatar(profile.getAvatar());
                document.setIsVerified(user.getIsVerified());
                document.setCreatedAt(profile.getCreatedAt());

                userDocumentRepository.save(document);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reindexAllPosts() {
        List<Post> posts = postMapper.selectList(
            Wrappers.<Post>lambdaQuery()
                .eq(Post::getStatus, 1)
        );

        for (Post post : posts) {
            UserProfile profile = userProfileMapper.selectOne(
                Wrappers.<UserProfile>lambdaQuery()
                    .eq(UserProfile::getUserId, post.getUserId())
            );

            PostDocument document = new PostDocument();
            document.setId(post.getId());
            document.setUserId(post.getUserId());
            document.setContent(post.getContent());
            document.setImages(post.getImages());
            document.setLocationName(post.getLocationName());
            document.setLongitude(post.getLongitude());
            document.setLatitude(post.getLatitude());
            document.setLikeCount(post.getLikeCount());
            document.setCommentCount(post.getCommentCount());
            document.setCreatedAt(post.getCreatedAt());

            if (profile != null) {
                document.setAuthorName(profile.getRealName());
                document.setAuthorAvatar(profile.getAvatar());
            }

            postDocumentRepository.save(document);
        }
    }
}
