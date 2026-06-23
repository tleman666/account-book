package com.example.accountbook.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.accountbook.common.Result;
import com.example.accountbook.dto.BillDTO;
import com.example.accountbook.service.BillService;
import com.example.accountbook.util.SessionUtil;
import com.example.accountbook.vo.BillVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;

    @GetMapping
    public Result<IPage<BillVO>> list(HttpServletRequest request,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                      @RequestParam(required = false) String type,
                                      @RequestParam(required = false) Long categoryId,
                                      @RequestParam(required = false) Integer pageNum,
                                      @RequestParam(required = false) Integer pageSize) {
        Long userId = SessionUtil.getCurrentUserId(request);
        return Result.success(billService.list(userId, startDate, endDate, type, categoryId, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public Result<BillVO> detail(HttpServletRequest request, @PathVariable Long id) {
        Long userId = SessionUtil.getCurrentUserId(request);
        return Result.success(billService.getById(userId, id));
    }

    @PostMapping
    public Result<BillVO> create(HttpServletRequest request, @Valid @RequestBody BillDTO dto) {
        Long userId = SessionUtil.getCurrentUserId(request);
        return Result.success(billService.create(userId, dto));
    }

    @PutMapping("/{id}")
    public Result<BillVO> update(HttpServletRequest request,
                                 @PathVariable Long id,
                                 @Valid @RequestBody BillDTO dto) {
        Long userId = SessionUtil.getCurrentUserId(request);
        return Result.success(billService.update(userId, id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        Long userId = SessionUtil.getCurrentUserId(request);
        billService.delete(userId, id);
        return Result.success();
    }
}
