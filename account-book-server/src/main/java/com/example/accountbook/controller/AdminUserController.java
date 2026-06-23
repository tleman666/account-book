package com.example.accountbook.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.accountbook.common.Result;
import com.example.accountbook.dto.AdminResetPasswordDTO;
import com.example.accountbook.dto.AdminUserCreateDTO;
import com.example.accountbook.dto.AdminUserUpdateDTO;
import com.example.accountbook.service.AdminUserService;
import com.example.accountbook.util.SessionUtil;
import com.example.accountbook.vo.AdminOverviewVO;
import com.example.accountbook.vo.AdminUserVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping("/overview")
    public Result<AdminOverviewVO> overview() {
        return Result.success(adminUserService.getOverview());
    }

    @GetMapping("/users")
    public Result<IPage<AdminUserVO>> listUsers(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "role", required = false) String role,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        return Result.success(adminUserService.listUsers(keyword, role, status, pageNum, pageSize));
    }

    @GetMapping("/users/{id}")
    public Result<AdminUserVO> getUser(@PathVariable Long id) {
        return Result.success(adminUserService.getUserDetail(id));
    }

    @PostMapping("/users")
    public Result<AdminUserVO> createUser(@Valid @RequestBody AdminUserCreateDTO dto) {
        return Result.success(adminUserService.createUser(dto));
    }

    @PutMapping("/users/{id}")
    public Result<AdminUserVO> updateUser(HttpServletRequest request,
                                          @PathVariable Long id,
                                          @Valid @RequestBody AdminUserUpdateDTO dto) {
        Long operatorId = SessionUtil.getCurrentUserId(request);
        return Result.success(adminUserService.updateUser(operatorId, id, dto));
    }

    @PutMapping("/users/{id}/password")
    public Result<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody AdminResetPasswordDTO dto) {
        adminUserService.resetPassword(id, dto);
        return Result.success();
    }

    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(HttpServletRequest request, @PathVariable Long id) {
        Long operatorId = SessionUtil.getCurrentUserId(request);
        adminUserService.deleteUser(operatorId, id);
        return Result.success();
    }
}
