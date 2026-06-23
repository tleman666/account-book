package com.example.accountbook.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.accountbook.dto.BillDTO;
import com.example.accountbook.vo.BillVO;

import java.time.LocalDate;

public interface BillService {

    IPage<BillVO> list(Long userId, LocalDate startDate, LocalDate endDate,
                       String type, Long categoryId, Integer pageNum, Integer pageSize);

    BillVO getById(Long userId, Long id);

    BillVO create(Long userId, BillDTO dto);

    BillVO update(Long userId, Long id, BillDTO dto);

    void delete(Long userId, Long id);
}
