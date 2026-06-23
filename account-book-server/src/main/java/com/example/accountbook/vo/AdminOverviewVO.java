package com.example.accountbook.vo;

import lombok.Data;

@Data
public class AdminOverviewVO {

    private Long totalUsers;
    private Long todayNewUsers;
    private Long monthNewUsers;
    private Long totalBills;
}
