package com.example.accountbook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.accountbook.entity.Category;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
