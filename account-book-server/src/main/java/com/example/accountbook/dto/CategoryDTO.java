package com.example.accountbook.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CategoryDTO {

    @NotBlank(message = "分类名称不能为空")
    private String name;

    @NotBlank(message = "分类类型不能为空")
    @Pattern(regexp = "income|expense", message = "分类类型只能是 income 或 expense")
    private String type;

    private Integer sortOrder;
}
