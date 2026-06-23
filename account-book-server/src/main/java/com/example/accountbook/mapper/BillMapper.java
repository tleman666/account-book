package com.example.accountbook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.accountbook.entity.Bill;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BillMapper extends BaseMapper<Bill> {
}
