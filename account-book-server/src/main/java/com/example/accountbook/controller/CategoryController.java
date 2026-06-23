package com.example.accountbook.controller;

import com.example.accountbook.common.Result;
import com.example.accountbook.dto.CategoryDTO;
import com.example.accountbook.entity.Category;
import com.example.accountbook.service.CategoryService;
import com.example.accountbook.util.SessionUtil;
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

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public Result<List<Category>> list(HttpServletRequest request,
                                     @RequestParam(required = false) String type) {
        Long userId = SessionUtil.getCurrentUserId(request);
        return Result.success(categoryService.list(userId, type));
    }

    @PostMapping
    public Result<Category> create(HttpServletRequest request, @Valid @RequestBody CategoryDTO dto) {
        Long userId = SessionUtil.getCurrentUserId(request);
        return Result.success(categoryService.create(userId, dto));
    }

    @PutMapping("/{id}")
    public Result<Category> update(HttpServletRequest request,
                                   @PathVariable Long id,
                                   @Valid @RequestBody CategoryDTO dto) {
        Long userId = SessionUtil.getCurrentUserId(request);
        return Result.success(categoryService.update(userId, id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        Long userId = SessionUtil.getCurrentUserId(request);
        categoryService.delete(userId, id);
        return Result.success();
    }
}
