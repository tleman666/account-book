package com.example.accountbook.service;

import com.example.accountbook.dto.CategoryDTO;
import com.example.accountbook.entity.Category;

import java.util.List;

public interface CategoryService {

    List<Category> list(Long userId, String type);

    Category create(Long userId, CategoryDTO dto);

    Category update(Long userId, Long id, CategoryDTO dto);

    void delete(Long userId, Long id);

    void initDefaultCategories(Long userId);

    Category getOwnedCategory(Long userId, Long categoryId);
}
