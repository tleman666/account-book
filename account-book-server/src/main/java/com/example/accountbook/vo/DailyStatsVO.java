package com.example.accountbook.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DailyStatsVO {

    private LocalDate date;
    private BigDecimal amount;
}
