package com.example.accountbook.service.impl;

import com.example.accountbook.entity.Bill;
import com.example.accountbook.service.StatsService;
import com.example.accountbook.support.BillQuerySupport;
import com.example.accountbook.vo.CategoryStatsVO;
import com.example.accountbook.vo.DailyStatsVO;
import com.example.accountbook.vo.MonthlyStatsVO;
import com.example.accountbook.vo.MonthlyTrendItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final BillQuerySupport billQuerySupport;

    @Override
    public MonthlyStatsVO getMonthlyStats(Long userId, int year, int month) {
        BigDecimal incomeTotal = billQuerySupport.sumByTypeAndMonth(userId, year, month, "income");
        BigDecimal expenseTotal = billQuerySupport.sumByTypeAndMonth(userId, year, month, "expense");
        MonthlyStatsVO vo = new MonthlyStatsVO();
        vo.setIncomeTotal(incomeTotal);
        vo.setExpenseTotal(expenseTotal);
        vo.setBalance(incomeTotal.subtract(expenseTotal));
        return vo;
    }

    @Override
    public List<CategoryStatsVO> getCategoryStats(Long userId, int year, int month, String type) {
        List<Bill> bills = billQuerySupport.listByUserAndMonth(userId, year, month, type);
        Map<Long, BigDecimal> amountByCategory = bills.stream()
                .collect(Collectors.groupingBy(
                        Bill::getCategoryId,
                        Collectors.reducing(BigDecimal.ZERO, Bill::getAmount, BigDecimal::add)));

        Map<Long, String> categoryNames = billQuerySupport.categoryNameMap(userId, amountByCategory.keySet());

        return amountByCategory.entrySet().stream()
                .filter(entry -> entry.getValue().compareTo(BigDecimal.ZERO) > 0)
                .map(entry -> {
                    CategoryStatsVO vo = new CategoryStatsVO();
                    vo.setCategoryId(entry.getKey());
                    vo.setCategoryName(categoryNames.getOrDefault(entry.getKey(), "未知分类"));
                    vo.setAmount(entry.getValue());
                    return vo;
                })
                .sorted(Comparator.comparing(CategoryStatsVO::getAmount).reversed())
                .toList();
    }

    @Override
    public List<DailyStatsVO> getDailyStats(Long userId, int year, int month, String type) {
        List<Bill> bills = billQuerySupport.listByUserAndMonth(userId, year, month, type);
        Map<LocalDate, BigDecimal> amountByDay = bills.stream()
                .collect(Collectors.groupingBy(
                        Bill::getBillDate,
                        Collectors.reducing(BigDecimal.ZERO, Bill::getAmount, BigDecimal::add)));

        return amountByDay.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    DailyStatsVO vo = new DailyStatsVO();
                    vo.setDate(entry.getKey());
                    vo.setAmount(entry.getValue());
                    return vo;
                })
                .toList();
    }

    @Override
    public List<MonthlyTrendItemVO> getTrend(Long userId, int endYear, int endMonth, int months) {
        int count = Math.min(Math.max(months, 1), 12);
        YearMonth end = YearMonth.of(endYear, endMonth);
        YearMonth start = end.minusMonths(count - 1L);

        LocalDate startDate = start.atDay(1);
        LocalDate endDate = end.atEndOfMonth();

        List<Bill> bills = billQuerySupport.listByUserAndDateRange(userId, startDate, endDate);
        Map<String, MonthlyTrendItemVO> map = new HashMap<>();
        for (Bill bill : bills) {
            int year = bill.getBillDate().getYear();
            int month = bill.getBillDate().getMonthValue();
            String key = year + "-" + month;
            MonthlyTrendItemVO item = map.computeIfAbsent(key, k -> {
                MonthlyTrendItemVO vo = new MonthlyTrendItemVO();
                vo.setYear(year);
                vo.setMonth(month);
                vo.setIncomeTotal(BigDecimal.ZERO);
                vo.setExpenseTotal(BigDecimal.ZERO);
                vo.setBalance(BigDecimal.ZERO);
                return vo;
            });
            if ("income".equals(bill.getType())) {
                item.setIncomeTotal(item.getIncomeTotal().add(bill.getAmount()));
            } else if ("expense".equals(bill.getType())) {
                item.setExpenseTotal(item.getExpenseTotal().add(bill.getAmount()));
            }
        }

        List<MonthlyTrendItemVO> result = new ArrayList<>();
        YearMonth cursor = start;
        while (!cursor.isAfter(end)) {
            String key = cursor.getYear() + "-" + cursor.getMonthValue();
            MonthlyTrendItemVO item = map.get(key);
            if (item == null) {
                item = new MonthlyTrendItemVO();
                item.setYear(cursor.getYear());
                item.setMonth(cursor.getMonthValue());
                item.setIncomeTotal(BigDecimal.ZERO);
                item.setExpenseTotal(BigDecimal.ZERO);
            }
            item.setBalance(item.getIncomeTotal().subtract(item.getExpenseTotal()));
            result.add(item);
            cursor = cursor.plusMonths(1);
        }
        return result;
    }
}
