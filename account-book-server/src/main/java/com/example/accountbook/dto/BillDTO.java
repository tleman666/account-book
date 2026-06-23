package com.example.accountbook.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BillDTO {

    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.01", message = "金额必须大于0")
    private BigDecimal amount;

    @NotBlank(message = "收支类型不能为空")
    @Pattern(regexp = "income|expense", message = "收支类型只能是 income 或 expense")
    private String type;

    @NotNull(message = "账单日期不能为空")
    private LocalDate billDate;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    private String remark;
}
