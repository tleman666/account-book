package com.example.accountbook.controller;

import com.example.accountbook.common.Result;
import com.example.accountbook.service.StatsService;
import com.example.accountbook.util.SessionUtil;
import com.example.accountbook.vo.CategoryStatsVO;
import com.example.accountbook.vo.DailyStatsVO;
import com.example.accountbook.vo.MonthlyStatsVO;
import com.example.accountbook.vo.MonthlyTrendItemVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/monthly")
    public Result<MonthlyStatsVO> monthly(HttpServletRequest request,
                                          @RequestParam int year,
                                          @RequestParam int month) {
        Long userId = SessionUtil.getCurrentUserId(request);
        return Result.success(statsService.getMonthlyStats(userId, year, month));
    }

    @GetMapping("/by-category")
    public Result<List<CategoryStatsVO>> byCategory(HttpServletRequest request,
                                                     @RequestParam int year,
                                                     @RequestParam int month,
                                                     @RequestParam(defaultValue = "expense") String type) {
        Long userId = SessionUtil.getCurrentUserId(request);
        return Result.success(statsService.getCategoryStats(userId, year, month, type));
    }

    @GetMapping("/daily")
    public Result<List<DailyStatsVO>> daily(HttpServletRequest request,
                                           @RequestParam int year,
                                           @RequestParam int month,
                                           @RequestParam(defaultValue = "expense") String type) {
        Long userId = SessionUtil.getCurrentUserId(request);
        return Result.success(statsService.getDailyStats(userId, year, month, type));
    }

    @GetMapping("/trend")
    public Result<List<MonthlyTrendItemVO>> trend(HttpServletRequest request,
                                                  @RequestParam(required = false) Integer year,
                                                  @RequestParam(required = false) Integer month,
                                                  @RequestParam(defaultValue = "6") int months) {
        Long userId = SessionUtil.getCurrentUserId(request);
        LocalDate now = LocalDate.now();
        int endYear = year != null ? year : now.getYear();
        int endMonth = month != null ? month : now.getMonthValue();
        return Result.success(statsService.getTrend(userId, endYear, endMonth, months));
    }
}
