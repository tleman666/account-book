package com.example.accountbook.service;

import com.example.accountbook.vo.CategoryStatsVO;
import com.example.accountbook.vo.DailyStatsVO;
import com.example.accountbook.vo.MonthlyStatsVO;
import com.example.accountbook.vo.MonthlyTrendItemVO;

import java.util.List;

public interface StatsService {

    MonthlyStatsVO getMonthlyStats(Long userId, int year, int month);

    List<CategoryStatsVO> getCategoryStats(Long userId, int year, int month, String type);

    List<DailyStatsVO> getDailyStats(Long userId, int year, int month, String type);

    List<MonthlyTrendItemVO> getTrend(Long userId, int endYear, int endMonth, int months);
}
