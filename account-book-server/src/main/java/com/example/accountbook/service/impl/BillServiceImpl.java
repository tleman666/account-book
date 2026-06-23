package com.example.accountbook.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.accountbook.common.ResultCode;
import com.example.accountbook.common.exception.BusinessException;
import com.example.accountbook.dto.BillDTO;
import com.example.accountbook.entity.Bill;
import com.example.accountbook.entity.Category;
import com.example.accountbook.mapper.BillMapper;
import com.example.accountbook.service.BillService;
import com.example.accountbook.service.CategoryService;
import com.example.accountbook.support.BillQuerySupport;
import com.example.accountbook.vo.BillVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class BillServiceImpl implements BillService {

    private final BillMapper billMapper;
    private final CategoryService categoryService;
    private final BillQuerySupport billQuerySupport;

    @Override
    public IPage<BillVO> list(Long userId, LocalDate startDate, LocalDate endDate,
                              String type, Long categoryId, Integer pageNum, Integer pageSize) {
        Page<Bill> page = new Page<>(
                pageNum != null && pageNum > 0 ? pageNum : 1,
                pageSize != null && pageSize > 0 ? pageSize : 1000
        );
        return billQuerySupport.selectBillPage(page, userId, startDate, endDate, type, categoryId);
    }

    @Override
    public BillVO getById(Long userId, Long id) {
        Bill bill = getOwnedBill(userId, id);
        Category category = categoryService.getOwnedCategory(userId, bill.getCategoryId());
        return billQuerySupport.toBillVO(bill, category.getName());
    }

    @Override
    public BillVO create(Long userId, BillDTO dto) {
        Category category = validateCategory(userId, dto);
        Bill bill = buildBill(userId, dto, category);
        billMapper.insert(bill);
        return getById(userId, bill.getId());
    }

    @Override
    public BillVO update(Long userId, Long id, BillDTO dto) {
        Bill existing = getOwnedBill(userId, id);
        Category category = validateCategory(userId, dto);
        Bill bill = buildBill(userId, dto, category);
        bill.setId(existing.getId());
        billMapper.updateById(bill);
        return getById(userId, id);
    }

    @Override
    public void delete(Long userId, Long id) {
        getOwnedBill(userId, id);
        billMapper.deleteById(id);
    }

    private Category validateCategory(Long userId, BillDTO dto) {
        Category category = categoryService.getOwnedCategory(userId, dto.getCategoryId());
        if (!category.getType().equals(dto.getType())) {
            throw new BusinessException("账单类型与分类类型不一致");
        }
        return category;
    }

    private Bill buildBill(Long userId, BillDTO dto, Category category) {
        Bill bill = new Bill();
        bill.setUserId(userId);
        bill.setCategoryId(category.getId());
        bill.setAmount(dto.getAmount());
        bill.setType(dto.getType());
        bill.setBillDate(dto.getBillDate());
        bill.setRemark(dto.getRemark());
        return bill;
    }

    private Bill getOwnedBill(Long userId, Long id) {
        Bill bill = billMapper.selectById(id);
        if (bill == null || !userId.equals(bill.getUserId())) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "账单不存在");
        }
        return bill;
    }
}
