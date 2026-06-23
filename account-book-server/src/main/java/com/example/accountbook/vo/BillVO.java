package com.example.accountbook.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BillVO {

    private Long id;
    private Long userId;
    private Long categoryId;
    private String categoryName;
    private BigDecimal amount;
    private String type;
    private LocalDate billDate;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
