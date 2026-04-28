package com.xiaoyou.social.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaoyou.social.entity.*;

import java.util.List;
import java.util.Map;

public interface PointsService {
    UserPoints getUserPoints(Long userId);
    int signIn(Long userId);
    boolean checkTodaySigned(Long userId);
    List<Integer> getSignCalendar(Long userId, Integer year, Integer month);
    
    int addPoints(Long userId, String type, String source, Long sourceId, 
                   int points, String description);
    int usePoints(Long userId, String type, String targetId, 
                  int points, String description);
    
    Page<PointTransaction> getTransactionList(Long userId, String type, int page, int size);
    
    void createDefaultMedals();
    List<Medal> getAllMedals();
    List<UserMedal> getUserMedals(Long userId);
    Page<UserMedal> getUserMedalsPage(Long userId, int page, int size);
    List<UserMedal> getDisplayedMedals(Long userId);
    
    void checkAndAwardMedal(Long userId, String conditionType, int currentValue);
    void toggleMedalDisplay(Long userId, Long userMedalId, boolean display);
    
    void handlePostCreated(Long userId, Long postId);
    void handlePostDeleted(Long userId, Long postId);
    void handleCommentCreated(Long userId, Long commentId);
    void handleCommentDeleted(Long userId, Long commentId);
    void handleLikeAction(Long userId, Long targetId, String targetType);
    void handleActivityRegistered(Long userId, Long activityId);
    void handleAlumniVerified(Long userId, Long inviterId);
    void handleJobPosted(Long userId, Long jobId);
    void handleDonation(Long userId, Long donationId);
    
    Map<String, Object> getPointsStats(Long userId);
    
    Page<PointsGoods> getGoodsList(Long userId, Integer category, int page, int size);
    PointsGoods getGoodsDetail(Long goodsId, Long userId);
    PointsExchange exchangeGoods(Long userId, Long goodsId);
    Page<PointsExchange> getUserExchangeRecords(Long userId, int page, int size);
}
