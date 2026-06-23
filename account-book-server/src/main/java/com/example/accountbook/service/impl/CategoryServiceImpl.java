package com.example.accountbook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.accountbook.common.ResultCode;
import com.example.accountbook.common.exception.BusinessException;
import com.example.accountbook.dto.CategoryDTO;
import com.example.accountbook.entity.Bill;
import com.example.accountbook.entity.Category;
import com.example.accountbook.mapper.BillMapper;
import com.example.accountbook.mapper.CategoryMapper;
import com.example.accountbook.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final BillMapper billMapper;

    @Override
    public List<Category> list(Long userId, String type) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, userId)
                .orderByAsc(Category::getSortOrder)
                .orderByAsc(Category::getId);
        if (StringUtils.hasText(type)) {
            wrapper.eq(Category::getType, type);
        }
        return categoryMapper.selectList(wrapper);
    }

    @Override
    public Category create(Long userId, CategoryDTO dto) {
        Category category = new Category();
        category.setUserId(userId);
        category.setName(dto.getName());
        category.setType(dto.getType());
        category.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        categoryMapper.insert(category);
        return category;
    }

    @Override
    public Category update(Long userId, Long id, CategoryDTO dto) {
        Category category = getOwnedCategory(userId, id);
        category.setName(dto.getName());
        category.setType(dto.getType());
        if (dto.getSortOrder() != null) {
            category.setSortOrder(dto.getSortOrder());
        }
        categoryMapper.updateById(category);
        return category;
    }

    @Override
    public void delete(Long userId, Long id) {
        getOwnedCategory(userId, id);
        Long billCount = billMapper.selectCount(new LambdaQueryWrapper<Bill>()
                .eq(Bill::getCategoryId, id));
        if (billCount > 0) {
            throw new BusinessException("分类下存在账单，无法删除");
        }
        categoryMapper.deleteById(id);
    }

    @Override
    public void initDefaultCategories(Long userId) {
        List<Category> defaults = new ArrayList<>();
        defaults.add(buildCategory(userId, "餐饮", "expense", 1));
        defaults.add(buildCategory(userId, "交通", "expense", 2));
        defaults.add(buildCategory(userId, "购物", "expense", 3));
        defaults.add(buildCategory(userId, "其他", "expense", 4));
        defaults.add(buildCategory(userId, "工资", "income", 1));
        defaults.add(buildCategory(userId, "奖金", "income", 2));
        defaults.add(buildCategory(userId, "其他", "income", 3));
        for (Category category : defaults) {
            categoryMapper.insert(category);
        }
    }

    @Override
    public Category getOwnedCategory(Long userId, Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null || !userId.equals(category.getUserId())) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "分类不存在");
        }
        return category;
    }

    private Category buildCategory(Long userId, String name, String type, int sortOrder) {
        Category category = new Category();
        category.setUserId(userId);
        category.setName(name);
        category.setType(type);
        category.setSortOrder(sortOrder);
        return category;
    }
}
