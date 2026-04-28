package com.xiaoyou.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaoyou.social.entity.*;
import com.xiaoyou.social.mapper.*;
import com.xiaoyou.social.service.PointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;

@Service
public class PointsServiceImpl implements PointsService {

    @Autowired
    private UserPointsMapper userPointsMapper;

    @Autowired
    private PointTransactionMapper pointTransactionMapper;

    @Autowired
    private SignRecordMapper signRecordMapper;

    @Autowired
    private MedalMapper medalMapper;

    @Autowired
    private UserMedalMapper userMedalMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PointsGoodsMapper pointsGoodsMapper;

    @Autowired
    private PointsExchangeMapper pointsExchangeMapper;

    private static final Map<String, Integer> POINTS_RULES = new HashMap<>();
    
    static {
        POINTS_RULES.put("SIGN_DAILY", 10);
        POINTS_RULES.put("SIGN_CONSECUTIVE_7", 50);
        POINTS_RULES.put("SIGN_CONSECUTIVE_30", 200);
        POINTS_RULES.put("POST_CREATE", 5);
        POINTS_RULES.put("COMMENT_CREATE", 2);
        POINTS_RULES.put("LIKE_GIVE", 1);
        POINTS_RULES.put("ACTIVITY_REGISTER", 10);
        POINTS_RULES.put("ALUMNI_VERIFY_INVITE", 50);
        POINTS_RULES.put("JOB_POST", 10);
        POINTS_RULES.put("DONATION", 20);
        POINTS_RULES.put("CIRCLE_CREATE", 30);
        POINTS_RULES.put("CIRCLE_JOIN", 5);
        POINTS_RULES.put("POST_LIKED_10", 20);
        POINTS_RULES.put("POST_COMMENTED_5", 15);
        POINTS_RULES.put("ESSENCE_POST", 30);
    }

    @Override
    public UserPoints getUserPoints(Long userId) {
        UserPoints points = userPointsMapper.selectOne(
            Wrappers.<UserPoints>lambdaQuery()
                .eq(UserPoints::getUserId, userId)
        );

        if (points == null) {
            points = new UserPoints();
            points.setUserId(userId);
            points.setTotalPoints(0);
            points.setAvailablePoints(0);
            points.setUsedPoints(0);
            points.setTotalSignDays(0);
            points.setConsecutiveSignDays(0);
            userPointsMapper.insert(points);
        }

        points.setTodaySigned(checkTodaySigned(userId));
        return points;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int signIn(Long userId) {
        if (checkTodaySigned(userId)) {
            throw new RuntimeException("今日已签到");
        }

        UserPoints points = getUserPoints(userId);
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        int basePoints = POINTS_RULES.getOrDefault("SIGN_DAILY", 10);
        int bonusPoints = 0;
        int newConsecutiveDays = 1;

        if (points.getLastSignDate() != null && points.getLastSignDate().isEqual(yesterday)) {
            newConsecutiveDays = points.getConsecutiveSignDays() + 1;
            
            if (newConsecutiveDays == 7) {
                bonusPoints += POINTS_RULES.getOrDefault("SIGN_CONSECUTIVE_7", 50);
            }
            if (newConsecutiveDays == 30) {
                bonusPoints += POINTS_RULES.getOrDefault("SIGN_CONSECUTIVE_30", 200);
            }
        }

        int totalPointsEarned = basePoints + bonusPoints;

        points.setTotalPoints(points.getTotalPoints() + totalPointsEarned);
        points.setAvailablePoints(points.getAvailablePoints() + totalPointsEarned);
        points.setTotalSignDays(points.getTotalSignDays() + 1);
        points.setConsecutiveSignDays(newConsecutiveDays);
        points.setLastSignDate(today);
        userPointsMapper.updateById(points);

        SignRecord record = new SignRecord();
        record.setUserId(userId);
        record.setSignDate(today);
        record.setPointsEarned(totalPointsEarned);
        record.setConsecutiveDays(newConsecutiveDays);
        signRecordMapper.insert(record);

        addPointsTransaction(userId, "SIGN", "SIGN_RECORD", record.getId(), 
            totalPointsEarned, 1, "每日签到获得" + totalPointsEarned + "积分");

        checkAndAwardMedal(userId, "TOTAL_SIGN_DAYS", points.getTotalSignDays());
        checkAndAwardMedal(userId, "CONSECUTIVE_SIGN_DAYS", newConsecutiveDays);

        return totalPointsEarned;
    }

    @Override
    public boolean checkTodaySigned(Long userId) {
        SignRecord record = signRecordMapper.selectOne(
            Wrappers.<SignRecord>lambdaQuery()
                .eq(SignRecord::getUserId, userId)
                .eq(SignRecord::getSignDate, LocalDate.now())
        );
        return record != null;
    }

    @Override
    public List<Integer> getSignCalendar(Long userId, Integer year, Integer month) {
        if (year == null) year = LocalDate.now().getYear();
        if (month == null) month = LocalDate.now().getMonthValue();

        YearMonth yearMonth = YearMonth.of(year, month);
        int daysInMonth = yearMonth.lengthOfMonth();
        List<Integer> signDays = new ArrayList<>();

        List<SignRecord> records = signRecordMapper.selectList(
            Wrappers.<SignRecord>lambdaQuery()
                .eq(SignRecord::getUserId, userId)
                .ge(SignRecord::getSignDate, yearMonth.atDay(1))
                .le(SignRecord::getSignDate, yearMonth.atEndOfMonth())
        );

        for (SignRecord record : records) {
            signDays.add(record.getSignDate().getDayOfMonth());
        }

        return signDays;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int addPoints(Long userId, String type, String source, Long sourceId,
                          int points, String description) {
        if (points <= 0) return 0;

        UserPoints userPoints = getUserPoints(userId);
        int beforePoints = userPoints.getAvailablePoints();
        int afterPoints = beforePoints + points;

        userPoints.setTotalPoints(userPoints.getTotalPoints() + points);
        userPoints.setAvailablePoints(afterPoints);
        userPointsMapper.updateById(userPoints);

        addPointsTransaction(userId, type, source, sourceId, points, 1, description);

        return points;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int usePoints(Long userId, String type, String targetId,
                          int points, String description) {
        if (points <= 0) return 0;

        UserPoints userPoints = getUserPoints(userId);
        if (userPoints.getAvailablePoints() < points) {
            throw new RuntimeException("积分不足");
        }

        int beforePoints = userPoints.getAvailablePoints();
        int afterPoints = beforePoints - points;

        userPoints.setAvailablePoints(afterPoints);
        userPoints.setUsedPoints(userPoints.getUsedPoints() + points);
        userPointsMapper.updateById(userPoints);

        addPointsTransaction(userId, type, "EXCHANGE", null, points, -1, description);

        return points;
    }

    private void addPointsTransaction(Long userId, String type, String source, Long sourceId,
                                        int points, int direction, String description) {
        UserPoints userPoints = getUserPoints(userId);
        int beforePoints = userPoints.getAvailablePoints();
        int afterPoints = direction > 0 ? beforePoints + points : beforePoints - points;

        PointTransaction transaction = new PointTransaction();
        transaction.setUserId(userId);
        transaction.setType(type);
        transaction.setSource(source);
        transaction.setSourceId(sourceId);
        transaction.setPoints(points);
        transaction.setBeforePoints(beforePoints);
        transaction.setAfterPoints(afterPoints);
        transaction.setDescription(description);
        transaction.setDirection(direction);
        pointTransactionMapper.insert(transaction);
    }

    @Override
    public Page<PointTransaction> getTransactionList(Long userId, String type, int page, int size) {
        return pointTransactionMapper.selectPage(
            new Page<>(page, size),
            Wrappers.<PointTransaction>lambdaQuery()
                .eq(PointTransaction::getUserId, userId)
                .eq(type != null && !type.isEmpty(), PointTransaction::getType, type)
                .orderByDesc(PointTransaction::getCreatedAt)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createDefaultMedals() {
        List<Medal> defaultMedals = Arrays.asList(
            createMedal("NEW_ALUMNI", "新手上路", "完成首次签到", "🌟", "#409eff", 1, "TOTAL_SIGN_DAYS", 1, "签到1天", 5),
            createMedal("SIGN_7", "坚持达人", "连续签到7天", "🔥", "#f56c6c", 1, "CONSECUTIVE_SIGN_DAYS", 7, "连续签到7天", 20),
            createMedal("SIGN_30", "签到之王", "连续签到30天", "👑", "#e6a23c", 1, "CONSECUTIVE_SIGN_DAYS", 30, "连续签到30天", 100),
            createMedal("SIGN_100", "元老级校友", "累计签到100天", "🏆", "#909399", 1, "TOTAL_SIGN_DAYS", 100, "累计签到100天", 200),
            createMedal("POST_10", "活跃校友", "发布10条动态", "📝", "#67c23a", 2, "TOTAL_POSTS", 10, "发布10条动态", 30),
            createMedal("POST_50", "社交达人", "发布50条动态", "💬", "#409eff", 2, "TOTAL_POSTS", 50, "发布50条动态", 100),
            createMedal("LIKE_100", "点赞狂魔", "点赞满100次", "❤️", "#f56c6c", 2, "TOTAL_LIKES", 100, "点赞100次", 20),
            createMedal("ACTIVITY_5", "活动达人", "参加5次活动", "🎉", "#e6a23c", 3, "TOTAL_ACTIVITIES", 5, "参加5次活动", 30),
            createMedal("ACTIVITY_20", "活动爱好者", "参加20次活动", "🏅", "#67c23a", 3, "TOTAL_ACTIVITIES", 20, "参加20次活动", 100),
            createMedal("INVITE_5", "热心校友", "成功邀请5位校友认证", "🤝", "#409eff", 4, "TOTAL_INVITES", 5, "邀请5位校友认证", 50),
            createMedal("INVITE_20", "人脉王", "成功邀请20位校友认证", "🌟", "#f56c6c", 4, "TOTAL_INVITES", 20, "邀请20位校友认证", 200),
            createMedal("ENTERPRISE_VERIFY", "企业先锋", "完成企业认证", "🏢", "#e6a23c", 5, "ENTERPRISE_VERIFY", 1, "完成企业认证", 50),
            createMedal("DONATION", "爱心校友", "完成首次捐赠", "💝", "#f56c6c", 6, "TOTAL_DONATIONS", 1, "完成首次捐赠", 30),
            createMedal("CIRCLE_CREATE", "圈主", "创建一个圈子", "👥", "#67c23a", 7, "CIRCLE_CREATE", 1, "创建一个圈子", 30),
            createMedal("CIRCLE_JOIN_10", "圈子达人", "加入10个圈子", "🔗", "#409eff", 7, "CIRCLE_JOIN", 10, "加入10个圈子", 20)
        );

        for (Medal medal : defaultMedals) {
            Medal existing = medalMapper.selectOne(
                Wrappers.<Medal>lambdaQuery()
                    .eq(Medal::getCode, medal.getCode())
            );
            if (existing == null) {
                medalMapper.insert(medal);
            }
        }
    }

    private Medal createMedal(String code, String name, String description, String icon, 
                                String color, int category, String conditionType, 
                                int conditionValue, String conditionDesc, int pointsReward) {
        Medal medal = new Medal();
        medal.setCode(code);
        medal.setName(name);
        medal.setDescription(description);
        medal.setIcon(icon);
        medal.setColor(color);
        medal.setCategory(category);
        medal.setConditionType(conditionType);
        medal.setConditionValue(conditionValue);
        medal.setConditionDesc(conditionDesc);
        medal.setPointsReward(pointsReward);
        medal.setSort(0);
        medal.setStatus(1);
        return medal;
    }

    @Override
    public List<Medal> getAllMedals() {
        return medalMapper.selectList(
            Wrappers.<Medal>lambdaQuery()
                .eq(Medal::getStatus, 1)
                .orderByAsc(Medal::getCategory)
                .orderByAsc(Medal::getSort)
                .orderByAsc(Medal::getId)
        );
    }

    @Override
    public List<UserMedal> getUserMedals(Long userId) {
        List<UserMedal> userMedals = userMedalMapper.selectList(
            Wrappers.<UserMedal>lambdaQuery()
                .eq(UserMedal::getUserId, userId)
        );

        Map<Long, UserMedal> userMedalMap = new HashMap<>();
        for (UserMedal um : userMedals) {
            userMedalMap.put(um.getMedalId(), um);
        }

        List<Medal> allMedals = getAllMedals();
        List<UserMedal> result = new ArrayList<>();

        for (Medal medal : allMedals) {
            UserMedal userMedal = userMedalMap.get(medal.getId());
            if (userMedal == null) {
                userMedal = new UserMedal();
                userMedal.setUserId(userId);
                userMedal.setMedalId(medal.getId());
                userMedal.setProgress(0);
                userMedal.setIsAchieved(0);
                userMedal.setIsDisplayed(0);
            }
            userMedal.setMedal(medal);
            result.add(userMedal);
        }

        return result;
    }

    @Override
    public Page<UserMedal> getUserMedalsPage(Long userId, int page, int size) {
        Page<UserMedal> userMedalPage = userMedalMapper.selectPage(
            new Page<>(page, size),
            Wrappers.<UserMedal>lambdaQuery()
                .eq(UserMedal::getUserId, userId)
                .orderByDesc(UserMedal::getIsAchieved)
                .orderByDesc(UserMedal::getAchievedAt)
        );

        for (UserMedal userMedal : userMedalPage.getRecords()) {
            Medal medal = medalMapper.selectById(userMedal.getMedalId());
            userMedal.setMedal(medal);
        }

        return userMedalPage;
    }

    @Override
    public List<UserMedal> getDisplayedMedals(Long userId) {
        List<UserMedal> medals = userMedalMapper.selectList(
            Wrappers.<UserMedal>lambdaQuery()
                .eq(UserMedal::getUserId, userId)
                .eq(UserMedal::getIsAchieved, 1)
                .eq(UserMedal::getIsDisplayed, 1)
                .orderByDesc(UserMedal::getAchievedAt)
        );

        for (UserMedal medal : medals) {
            Medal m = medalMapper.selectById(medal.getMedalId());
            medal.setMedal(m);
        }

        return medals;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkAndAwardMedal(Long userId, String conditionType, int currentValue) {
        List<Medal> medals = medalMapper.selectList(
            Wrappers.<Medal>lambdaQuery()
                .eq(Medal::getConditionType, conditionType)
                .eq(Medal::getStatus, 1)
        );

        for (Medal medal : medals) {
            if (currentValue >= medal.getConditionValue()) {
                UserMedal existing = userMedalMapper.selectOne(
                    Wrappers.<UserMedal>lambdaQuery()
                        .eq(UserMedal::getUserId, userId)
                        .eq(UserMedal::getMedalId, medal.getId())
                );

                if (existing == null) {
                    existing = new UserMedal();
                    existing.setUserId(userId);
                    existing.setMedalId(medal.getId());
                    existing.setProgress(currentValue);
                    existing.setIsAchieved(1);
                    existing.setAchievedAt(LocalDateTime.now());
                    existing.setIsDisplayed(1);
                    userMedalMapper.insert(existing);

                    if (medal.getPointsReward() != null && medal.getPointsReward() > 0) {
                        addPoints(userId, "MEDAL", "MEDAL_AWARD", existing.getId(),
                            medal.getPointsReward(), "获得勋章【" + medal.getName() + "】奖励积分");
                    }
                } else if (existing.getIsAchieved() == 0) {
                    existing.setIsAchieved(1);
                    existing.setAchievedAt(LocalDateTime.now());
                    userMedalMapper.updateById(existing);

                    if (medal.getPointsReward() != null && medal.getPointsReward() > 0) {
                        addPoints(userId, "MEDAL", "MEDAL_AWARD", existing.getId(),
                            medal.getPointsReward(), "获得勋章【" + medal.getName() + "】奖励积分");
                    }
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleMedalDisplay(Long userId, Long userMedalId, boolean display) {
        UserMedal userMedal = userMedalMapper.selectById(userMedalId);
        if (userMedal == null || !userMedal.getUserId().equals(userId)) {
            throw new RuntimeException("勋章不存在或无权操作");
        }

        if (display) {
            long displayedCount = userMedalMapper.selectCount(
                Wrappers.<UserMedal>lambdaQuery()
                    .eq(UserMedal::getUserId, userId)
                    .eq(UserMedal::getIsDisplayed, 1)
            );
            if (displayedCount >= 6) {
                throw new RuntimeException("最多只能展示6枚勋章");
            }
        }

        userMedal.setIsDisplayed(display ? 1 : 0);
        userMedalMapper.updateById(userMedal);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handlePostCreated(Long userId, Long postId) {
        int points = POINTS_RULES.getOrDefault("POST_CREATE", 5);
        addPoints(userId, "POST", "POST", postId, points, "发布动态获得" + points + "积分");

        checkAndAwardMedal(userId, "TOTAL_POSTS", getUserPostCount(userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleCommentCreated(Long userId, Long commentId) {
        int points = POINTS_RULES.getOrDefault("COMMENT_CREATE", 2);
        addPoints(userId, "COMMENT", "COMMENT", commentId, points, "发表评论获得" + points + "积分");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleLikeAction(Long userId, Long targetId, String targetType) {
        int points = POINTS_RULES.getOrDefault("LIKE_GIVE", 1);
        addPoints(userId, "LIKE", targetType, targetId, points, "点赞获得" + points + "积分");

        checkAndAwardMedal(userId, "TOTAL_LIKES", getUserLikeCount(userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleActivityRegistered(Long userId, Long activityId) {
        int points = POINTS_RULES.getOrDefault("ACTIVITY_REGISTER", 10);
        addPoints(userId, "ACTIVITY", "ACTIVITY_REG", activityId, points, "报名活动获得" + points + "积分");

        checkAndAwardMedal(userId, "TOTAL_ACTIVITIES", getUserActivityCount(userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleAlumniVerified(Long userId, Long inviterId) {
        if (inviterId != null && inviterId > 0) {
            int points = POINTS_RULES.getOrDefault("ALUMNI_VERIFY_INVITE", 50);
            addPoints(inviterId, "INVITE", "ALUMNI_VERIFY", userId, points, 
                "成功邀请校友认证获得" + points + "积分");

            checkAndAwardMedal(inviterId, "TOTAL_INVITES", getUserInviteCount(inviterId));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleJobPosted(Long userId, Long jobId) {
        int points = POINTS_RULES.getOrDefault("JOB_POST", 10);
        addPoints(userId, "JOB", "JOB_POST", jobId, points, "发布招聘信息获得" + points + "积分");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleDonation(Long userId, Long donationId) {
        int points = POINTS_RULES.getOrDefault("DONATION", 20);
        addPoints(userId, "DONATION", "DONATION", donationId, points, "完成捐赠获得" + points + "积分");

        checkAndAwardMedal(userId, "TOTAL_DONATIONS", 1);
    }

    private int getUserPostCount(Long userId) {
        return 0;
    }

    private int getUserLikeCount(Long userId) {
        return 0;
    }

    private int getUserActivityCount(Long userId) {
        return 0;
    }

    private int getUserInviteCount(Long userId) {
        return 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handlePostDeleted(Long userId, Long postId) {
        int points = POINTS_RULES.getOrDefault("POST_CREATE", 5);
        usePoints(userId, "POST_DELETE", String.valueOf(postId), points, "删除动态扣减" + points + "积分");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleCommentDeleted(Long userId, Long commentId) {
        int points = POINTS_RULES.getOrDefault("COMMENT_CREATE", 2);
        usePoints(userId, "COMMENT_DELETE", String.valueOf(commentId), points, "删除评论扣减" + points + "积分");
    }

    @Override
    public Page<PointsGoods> getGoodsList(Long userId, Integer category, int page, int size) {
        Page<PointsGoods> pageParam = new Page<>(page, size);
        
        Page<PointsGoods> result = pointsGoodsMapper.selectPage(pageParam,
            Wrappers.<PointsGoods>lambdaQuery()
                .eq(PointsGoods::getStatus, 1)
                .eq(category != null, PointsGoods::getCategory, category)
                .orderByAsc(PointsGoods::getSort)
                .orderByDesc(PointsGoods::getId)
        );

        UserPoints userPoints = getUserPoints(userId);
        for (PointsGoods goods : result.getRecords()) {
            goods.setCanExchange(userPoints.getAvailablePoints() >= goods.getPointsPrice() 
                && goods.getStock() > 0);
        }

        return result;
    }

    @Override
    public PointsGoods getGoodsDetail(Long goodsId, Long userId) {
        PointsGoods goods = pointsGoodsMapper.selectById(goodsId);
        if (goods == null || goods.getStatus() != 1) {
            throw new RuntimeException("商品不存在");
        }

        UserPoints userPoints = getUserPoints(userId);
        goods.setCanExchange(userPoints.getAvailablePoints() >= goods.getPointsPrice() 
            && goods.getStock() > 0);

        if (goods.getExchangeLimit() != null && goods.getExchangeLimit() > 0) {
            Long exchangeCount = pointsExchangeMapper.selectCount(
                Wrappers.<PointsExchange>lambdaQuery()
                    .eq(PointsExchange::getUserId, userId)
                    .eq(PointsExchange::getTargetId, goodsId)
            );
            goods.setUserExchangeCount(exchangeCount.intValue());
            goods.setCanExchange(goods.getCanExchange() && exchangeCount < goods.getExchangeLimit());
        }

        return goods;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PointsExchange exchangeGoods(Long userId, Long goodsId) {
        PointsGoods goods = getGoodsDetail(goodsId, userId);
        
        if (!goods.getCanExchange()) {
            if (goods.getStock() <= 0) {
                throw new RuntimeException("商品库存不足");
            }
            if (goods.getExchangeLimit() != null && goods.getExchangeLimit() > 0 
                && goods.getUserExchangeCount() >= goods.getExchangeLimit()) {
                throw new RuntimeException("超出兑换限制");
            }
            throw new RuntimeException("积分不足");
        }

        usePoints(userId, "EXCHANGE", String.valueOf(goodsId), goods.getPointsPrice(), 
            "兑换【" + goods.getName() + "】扣减" + goods.getPointsPrice() + "积分");

        goods.setStock(goods.getStock() - 1);
        goods.setSoldCount(goods.getSoldCount() + 1);
        pointsGoodsMapper.updateById(goods);

        PointsExchange exchange = new PointsExchange();
        exchange.setUserId(userId);
        exchange.setExchangeType("GOODS");
        exchange.setTargetId(goodsId);
        exchange.setPointsUsed(goods.getPointsPrice());
        exchange.setTitle(goods.getName());
        exchange.setDescription(goods.getDescription());
        exchange.setRewardValue(goods.getRewardValue());
        exchange.setStatus("SUCCESS");
        pointsExchangeMapper.insert(exchange);

        return exchange;
    }

    @Override
    public Page<PointsExchange> getUserExchangeRecords(Long userId, int page, int size) {
        Page<PointsExchange> result = pointsExchangeMapper.selectPage(
            new Page<>(page, size),
            Wrappers.<PointsExchange>lambdaQuery()
                .eq(PointsExchange::getUserId, userId)
                .orderByDesc(PointsExchange::getCreatedAt)
        );

        for (PointsExchange exchange : result.getRecords()) {
            if ("GOODS".equals(exchange.getExchangeType()) && exchange.getTargetId() != null) {
                PointsGoods goods = pointsGoodsMapper.selectById(exchange.getTargetId());
                if (goods != null) {
                    exchange.setTitle(goods.getName());
                }
            }
        }

        return result;
    }
}
