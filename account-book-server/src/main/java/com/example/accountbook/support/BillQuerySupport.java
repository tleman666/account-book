package com.example.accountbook.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.accountbook.entity.Bill;
import com.example.accountbook.entity.Category;
import com.example.accountbook.mapper.BillMapper;
import com.example.accountbook.mapper.CategoryMapper;
import com.example.accountbook.vo.BillVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BillQuerySupport {

    private final BillMapper billMapper;
    private final CategoryMapper categoryMapper;

    public BigDecimal sumByTypeAndMonth(Long userId, int year, int month, String type) {
        QueryWrapper<Bill> wrapper = new QueryWrapper<>();
        wrapper.select("COALESCE(SUM(amount), 0)");
        wrapper.eq("user_id", userId)
                .eq("type", type)
                .apply("YEAR(bill_date) = {0}", year)
                .apply("MONTH(bill_date) = {0}", month);
        return firstBigDecimal(billMapper.selectObjs(wrapper));
    }

    public List<Bill> listByUserAndMonth(Long userId, int year, int month, String type) {
        return billMapper.selectList(new LambdaQueryWrapper<Bill>()
                .eq(Bill::getUserId, userId)
                .eq(Bill::getType, type)
                .apply("YEAR(bill_date) = {0}", year)
                .apply("MONTH(bill_date) = {0}", month));
    }

    public List<Bill> listByUserAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return billMapper.selectList(new LambdaQueryWrapper<Bill>()
                .eq(Bill::getUserId, userId)
                .ge(Bill::getBillDate, startDate)
                .le(Bill::getBillDate, endDate));
    }

    public IPage<BillVO> selectBillPage(Page<Bill> page, Long userId, LocalDate startDate, LocalDate endDate,
                                        String type, Long categoryId) {
        IPage<Bill> billPage = billMapper.selectPage(page, buildListWrapper(userId, startDate, endDate, type, categoryId));
        Map<Long, String> categoryNames = categoryNameMap(userId, billPage.getRecords().stream()
                .map(Bill::getCategoryId)
                .collect(Collectors.toSet()));

        Page<BillVO> voPage = new Page<>(billPage.getCurrent(), billPage.getSize(), billPage.getTotal());
        voPage.setRecords(billPage.getRecords().stream()
                .map(bill -> toBillVO(bill, categoryNames))
                .toList());
        return voPage;
    }

    public BillVO toBillVO(Bill bill, String categoryName) {
        BillVO vo = new BillVO();
        vo.setId(bill.getId());
        vo.setUserId(bill.getUserId());
        vo.setCategoryId(bill.getCategoryId());
        vo.setCategoryName(categoryName);
        vo.setAmount(bill.getAmount());
        vo.setType(bill.getType());
        vo.setBillDate(bill.getBillDate());
        vo.setRemark(bill.getRemark());
        vo.setCreateTime(bill.getCreateTime());
        vo.setUpdateTime(bill.getUpdateTime());
        return vo;
    }

    public Map<Long, String> categoryNameMap(Long userId, Collection<Long> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Category> categories = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, userId)
                .in(Category::getId, categoryIds));
        return categories.stream()
                .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));
    }

    private LambdaQueryWrapper<Bill> buildListWrapper(Long userId, LocalDate startDate, LocalDate endDate,
                                                    String type, Long categoryId) {
        LambdaQueryWrapper<Bill> wrapper = new LambdaQueryWrapper<Bill>()
                .eq(Bill::getUserId, userId)
                .orderByDesc(Bill::getBillDate)
                .orderByDesc(Bill::getId);
        if (startDate != null) {
            wrapper.ge(Bill::getBillDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(Bill::getBillDate, endDate);
        }
        if (StringUtils.hasText(type)) {
            wrapper.eq(Bill::getType, type);
        }
        if (categoryId != null) {
            wrapper.eq(Bill::getCategoryId, categoryId);
        }
        return wrapper;
    }

    private BillVO toBillVO(Bill bill, Map<Long, String> categoryNames) {
        return toBillVO(bill, categoryNames.get(bill.getCategoryId()));
    }

    private BigDecimal firstBigDecimal(List<Object> values) {
        if (values == null || values.isEmpty() || values.get(0) == null) {
            return BigDecimal.ZERO;
        }
        Object value = values.get(0);
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        return new BigDecimal(value.toString());
    }
}
