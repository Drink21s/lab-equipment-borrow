package com.lab.borrow.controller;

import com.lab.borrow.common.PageResult;
import com.lab.borrow.common.Result;
import com.lab.borrow.dto.ApplySubmitDTO;
import com.lab.borrow.dto.AuditDTO;
import com.lab.borrow.service.BorrowService;
import com.lab.borrow.vo.BorrowApplyVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "借用业务")
@RestController
@RequestMapping("/api/borrow")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    @Operation(summary = "提交借用申请")
    @PostMapping("/apply")
    public Result<Map<String, Object>> submit(@Valid @RequestBody ApplySubmitDTO dto) {
        return Result.success(borrowService.submit(dto));
    }

    @Operation(summary = "我的申请分页")
    @GetMapping("/my")
    public Result<PageResult<BorrowApplyVO>> my(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) Integer status) {
        return Result.success(borrowService.my(page, size, status));
    }

    @Operation(summary = "待审批列表")
    @GetMapping("/pending")
    public Result<PageResult<BorrowApplyVO>> pending(@RequestParam(defaultValue = "1") long page,
                                                     @RequestParam(defaultValue = "10") long size,
                                                     @RequestParam(required = false) String keyword) {
        return Result.success(borrowService.pending(page, size, keyword));
    }

    @Operation(summary = "借用记录查询")
    @GetMapping("/records")
    public Result<PageResult<BorrowApplyVO>> records(@RequestParam(defaultValue = "1") long page,
                                                     @RequestParam(defaultValue = "10") long size,
                                                     @RequestParam(required = false) String keyword,
                                                     @RequestParam(required = false) Integer status,
                                                     @RequestParam(required = false) Boolean overdue) {
        return Result.success(borrowService.records(page, size, keyword, status, overdue));
    }

    @Operation(summary = "审批申请")
    @PutMapping("/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @Valid @RequestBody AuditDTO dto) {
        borrowService.audit(id, dto);
        return Result.success();
    }

    @Operation(summary = "领用登记")
    @PutMapping("/{id}/lend")
    public Result<Void> lend(@PathVariable Long id) {
        borrowService.lend(id);
        return Result.success();
    }

    @Operation(summary = "归还登记")
    @PutMapping("/{id}/return")
    public Result<Void> returnApply(@PathVariable Long id,
                                    @RequestBody(required = false) Map<String, List<Long>> body) {
        List<Long> equipmentIds = body == null ? null : body.get("equipmentIds");
        borrowService.returnApply(id, equipmentIds);
        return Result.success();
    }
}
