package com.example.accountbook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.accountbook.common.UserRole;
import com.example.accountbook.common.UserStatus;
import com.example.accountbook.common.exception.BusinessException;
import com.example.accountbook.common.ResultCode;
import com.example.accountbook.dto.AdminResetPasswordDTO;
import com.example.accountbook.dto.AdminUserCreateDTO;
import com.example.accountbook.dto.AdminUserUpdateDTO;
import com.example.accountbook.entity.Bill;
import com.example.accountbook.entity.Category;
import com.example.accountbook.entity.User;
import com.example.accountbook.mapper.BillMapper;
import com.example.accountbook.mapper.CategoryMapper;
import com.example.accountbook.mapper.UserMapper;
import com.example.accountbook.service.AdminUserService;
import com.example.accountbook.service.CategoryService;
import com.example.accountbook.vo.AdminOverviewVO;
import com.example.accountbook.vo.AdminUserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private final UserMapper userMapper;
    private final BillMapper billMapper;
    private final CategoryMapper categoryMapper;
    private final CategoryService categoryService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public AdminOverviewVO getOverview() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        AdminOverviewVO vo = new AdminOverviewVO();
        vo.setTotalUsers(userMapper.selectCount(null));
        vo.setTodayNewUsers(userMapper.selectCount(new LambdaQueryWrapper<User>()
                .ge(User::getCreateTime, todayStart)));
        vo.setMonthNewUsers(userMapper.selectCount(new LambdaQueryWrapper<User>()
                .ge(User::getCreateTime, monthStart)));
        vo.setTotalBills(billMapper.selectCount(null));
        return vo;
    }

    @Override
    public IPage<AdminUserVO> listUsers(String keyword, String role, Integer status, int pageNum, int pageSize) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .orderByDesc(User::getCreateTime);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword).or().like(User::getNickname, keyword));
        }
        if (StringUtils.hasText(role)) {
            wrapper.eq(User::getRole, role);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }

        Page<User> page = new Page<>(pageNum > 0 ? pageNum : 1, pageSize > 0 ? pageSize : 10);
        IPage<User> userPage = userMapper.selectPage(page, wrapper);

        Page<AdminUserVO> voPage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        voPage.setRecords(userPage.getRecords().stream().map(this::toAdminUserVO).toList());
        return voPage;
    }

    @Override
    public AdminUserVO getUserDetail(Long id) {
        User user = getUserOrThrow(id);
        AdminUserVO vo = toAdminUserVO(user);
        vo.setBillCount(billMapper.selectCount(new LambdaQueryWrapper<Bill>().eq(Bill::getUserId, id)));
        vo.setCategoryCount(categoryMapper.selectCount(new LambdaQueryWrapper<Category>().eq(Category::getUserId, id)));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminUserVO createUser(AdminUserCreateDTO dto) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname() : dto.getUsername());
        user.setRole(UserRole.USER);
        user.setStatus(UserStatus.ENABLED);
        userMapper.insert(user);
        categoryService.initDefaultCategories(user.getId());
        return getUserDetail(user.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminUserVO updateUser(Long operatorId, Long id, AdminUserUpdateDTO dto) {
        User user = getUserOrThrow(id);

        if (StringUtils.hasText(dto.getNickname())) {
            user.setNickname(dto.getNickname());
        }
        if (StringUtils.hasText(dto.getRole())) {
            validateRoleChange(operatorId, id, user, dto.getRole());
            user.setRole(dto.getRole());
        }
        if (dto.getStatus() != null) {
            if (operatorId.equals(id) && dto.getStatus() == UserStatus.DISABLED) {
                throw new BusinessException("不能禁用当前登录账号");
            }
            user.setStatus(dto.getStatus());
        }
        userMapper.updateById(user);
        return getUserDetail(id);
    }

    @Override
    public void resetPassword(Long id, AdminResetPasswordDTO dto) {
        User user = getUserOrThrow(id);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        userMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long operatorId, Long id) {
        if (operatorId.equals(id)) {
            throw new BusinessException("不能删除当前登录账号");
        }
        User user = getUserOrThrow(id);
        if (UserRole.ADMIN.equals(user.getRole())) {
            throw new BusinessException("不能删除管理员账号");
        }
        billMapper.delete(new LambdaQueryWrapper<Bill>().eq(Bill::getUserId, id));
        categoryMapper.delete(new LambdaQueryWrapper<Category>().eq(Category::getUserId, id));
        userMapper.deleteById(id);
    }

    private void validateRoleChange(Long operatorId, Long targetId, User target, String newRole) {
        if (!UserRole.USER.equals(newRole) && !UserRole.ADMIN.equals(newRole)) {
            throw new BusinessException("无效的角色");
        }
        if (operatorId.equals(targetId) && UserRole.USER.equals(newRole)) {
            throw new BusinessException("不能将自己降为普通用户");
        }
        if (UserRole.ADMIN.equals(target.getRole()) && UserRole.USER.equals(newRole)) {
            long adminCount = userMapper.selectCount(new LambdaQueryWrapper<User>()
                    .eq(User::getRole, UserRole.ADMIN));
            if (adminCount <= 1) {
                throw new BusinessException("系统至少保留一名管理员");
            }
        }
    }

    private User getUserOrThrow(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "用户不存在");
        }
        return user;
    }

    private AdminUserVO toAdminUserVO(User user) {
        AdminUserVO vo = new AdminUserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRole(user.getRole() != null ? user.getRole() : UserRole.USER);
        vo.setStatus(user.getStatus() != null ? user.getStatus() : UserStatus.ENABLED);
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }
}
