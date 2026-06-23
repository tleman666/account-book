package com.example.accountbook.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MonthlyStatsVO {

    private BigDecimal incomeTotal;
    private BigDecimal expenseTotal;
    private BigDecimal balance;
}
