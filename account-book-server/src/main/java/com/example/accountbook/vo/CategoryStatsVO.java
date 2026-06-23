package com.example.accountbook.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CategoryStatsVO {

    private Long categoryId;
    private String categoryName;
    private BigDecimal amount;
}
