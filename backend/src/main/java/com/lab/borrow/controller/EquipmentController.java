package com.lab.borrow.controller;

import com.lab.borrow.common.PageResult;
import com.lab.borrow.common.Result;
import com.lab.borrow.dto.EquipmentSaveDTO;
import com.lab.borrow.entity.Equipment;
import com.lab.borrow.service.EquipmentService;
import com.lab.borrow.vo.EquipmentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "设备管理")
@RestController
@RequestMapping("/api/equipments")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;

    @Operation(summary = "设备分页查询")
    @GetMapping
    public Result<PageResult<EquipmentVO>> page(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) Long categoryId,
                                                @RequestParam(required = false) Integer status) {
        return Result.success(equipmentService.page(page, size, keyword, categoryId, status));
    }

    @Operation(summary = "查询在库设备（供借用选择）")
    @GetMapping("/available")
    public Result<List<EquipmentVO>> available() {
        return Result.success(equipmentService.listAvailable());
    }

    @Operation(summary = "设备详情")
    @GetMapping("/{id}")
    public Result<EquipmentVO> get(@PathVariable Long id) {
        return Result.success(equipmentService.get(id));
    }

    @Operation(summary = "新增设备")
    @PostMapping
    public Result<Equipment> create(@Valid @RequestBody EquipmentSaveDTO dto) {
        return Result.success(equipmentService.create(dto));
    }

    @Operation(summary = "修改设备")
    @PutMapping("/{id}")
    public Result<Equipment> update(@PathVariable Long id, @Valid @RequestBody EquipmentSaveDTO dto) {
        return Result.success(equipmentService.update(id, dto));
    }

    @Operation(summary = "设备状态维护")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        equipmentService.updateStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "设备报废")
    @PutMapping("/{id}/scrap")
    public Result<Void> scrap(@PathVariable Long id, @RequestParam(required = false) String remark) {
        equipmentService.scrap(id, remark);
        return Result.success();
    }

    @Operation(summary = "删除设备")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        equipmentService.delete(id);
        return Result.success();
    }
}
