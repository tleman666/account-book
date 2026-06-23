package com.example.accountbook.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MonthlyTrendItemVO {
    private int year;
    private int month;
    private BigDecimal incomeTotal;
    private BigDecimal expenseTotal;
    private BigDecimal balance;
}
