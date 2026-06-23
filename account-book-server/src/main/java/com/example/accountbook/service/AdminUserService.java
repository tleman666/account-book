package com.example.accountbook.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.accountbook.dto.AdminResetPasswordDTO;
import com.example.accountbook.dto.AdminUserCreateDTO;
import com.example.accountbook.dto.AdminUserUpdateDTO;
import com.example.accountbook.vo.AdminOverviewVO;
import com.example.accountbook.vo.AdminUserVO;

public interface AdminUserService {

    AdminOverviewVO getOverview();

    IPage<AdminUserVO> listUsers(String keyword, String role, Integer status, int pageNum, int pageSize);

    AdminUserVO getUserDetail(Long id);

    AdminUserVO createUser(AdminUserCreateDTO dto);

    AdminUserVO updateUser(Long operatorId, Long id, AdminUserUpdateDTO dto);

    void resetPassword(Long id, AdminResetPasswordDTO dto);

    void deleteUser(Long operatorId, Long id);
}
