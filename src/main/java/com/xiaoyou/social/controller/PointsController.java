package com.xiaoyou.social.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaoyou.social.common.Result;
import com.xiaoyou.social.entity.*;
import com.xiaoyou.social.service.PointsService;
import com.xiaoyou.social.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/points")
public class PointsController {

    @Autowired
    private PointsService pointsService;

    @Autowired
    private UserService userService;

    @GetMapping("/my")
    public Result<UserPoints> getMyPoints() {
        Long userId = userService.getCurrentUserId();
        UserPoints points = pointsService.getUserPoints(userId);
        return Result.success(points);
    }

    @PostMapping("/sign")
    public Result<Integer> signIn() {
        Long userId = userService.getCurrentUserId();
        int points = pointsService.signIn(userId);
        return Result.success(points);
    }

    @GetMapping("/sign/check")
    public Result<Boolean> checkTodaySigned() {
        Long userId = userService.getCurrentUserId();
        boolean signed = pointsService.checkTodaySigned(userId);
        return Result.success(signed);
    }

    @GetMapping("/sign/calendar")
    public Result<List<Integer>> getSignCalendar(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        Long userId = userService.getCurrentUserId();
        List<Integer> signDays = pointsService.getSignCalendar(userId, year, month);
        return Result.success(signDays);
    }

    @GetMapping("/transactions")
    public Result<Page<PointTransaction>> getTransactionList(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = userService.getCurrentUserId();
        Page<PointTransaction> transactions = pointsService.getTransactionList(userId, type, page, size);
        return Result.success(transactions);
    }

    @GetMapping("/medals/all")
    public Result<List<Medal>> getAllMedals() {
        List<Medal> medals = pointsService.getAllMedals();
        return Result.success(medals);
    }

    @GetMapping("/medals/my")
    public Result<List<UserMedal>> getMyMedals() {
        Long userId = userService.getCurrentUserId();
        List<UserMedal> medals = pointsService.getUserMedals(userId);
        return Result.success(medals);
    }

    @GetMapping("/medals/my/page")
    public Result<Page<UserMedal>> getMyMedalsPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = userService.getCurrentUserId();
        Page<UserMedal> medals = pointsService.getUserMedalsPage(userId, page, size);
        return Result.success(medals);
    }

    @GetMapping("/medals/displayed")
    public Result<List<UserMedal>> getDisplayedMedals(@RequestParam Long userId) {
        List<UserMedal> medals = pointsService.getDisplayedMedals(userId);
        return Result.success(medals);
    }

    @PostMapping("/medals/{userMedalId}/display")
    public Result<Void> toggleMedalDisplay(
            @PathVariable Long userMedalId,
            @RequestParam Boolean display) {
        Long userId = userService.getCurrentUserId();
        pointsService.toggleMedalDisplay(userId, userMedalId, display);
        return Result.success();
    }

    @PostMapping("/medals/init")
    public Result<Void> initDefaultMedals() {
        pointsService.createDefaultMedals();
        return Result.success();
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getPointsStats() {
        Long userId = userService.getCurrentUserId();
        Map<String, Object> stats = pointsService.getPointsStats(userId);
        return Result.success(stats);
    }

    @GetMapping("/goods")
    public Result<Page<PointsGoods>> getGoodsList(
            @RequestParam(required = false) Integer category,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = userService.getCurrentUserId();
        Page<PointsGoods> goods = pointsService.getGoodsList(userId, category, page, size);
        return Result.success(goods);
    }

    @GetMapping("/goods/{goodsId}")
    public Result<PointsGoods> getGoodsDetail(@PathVariable Long goodsId) {
        Long userId = userService.getCurrentUserId();
        PointsGoods goods = pointsService.getGoodsDetail(goodsId, userId);
        return Result.success(goods);
    }

    @PostMapping("/goods/{goodsId}/exchange")
    public Result<PointsExchange> exchangeGoods(@PathVariable Long goodsId) {
        Long userId = userService.getCurrentUserId();
        PointsExchange exchange = pointsService.exchangeGoods(userId, goodsId);
        return Result.success(exchange);
    }

    @GetMapping("/exchanges")
    public Result<Page<PointsExchange>> getExchangeRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = userService.getCurrentUserId();
        Page<PointsExchange> records = pointsService.getUserExchangeRecords(userId, page, size);
        return Result.success(records);
    }
}
