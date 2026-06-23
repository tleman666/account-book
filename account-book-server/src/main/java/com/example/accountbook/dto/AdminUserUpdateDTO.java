package com.example.accountbook.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminUserUpdateDTO {

    @Size(max = 50, message = "昵称不能超过50个字符")
    private String nickname;

    private String role;

    private Integer status;
}
