package com.lab.borrow.controller;

import com.lab.borrow.common.Result;
import com.lab.borrow.dto.CategorySaveDTO;
import com.lab.borrow.entity.EquipmentCategory;
import com.lab.borrow.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "设备分类")
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "设备分类查询")
    @GetMapping
    public Result<List<EquipmentCategory>> list() {
        return Result.success(categoryService.list());
    }

    @Operation(summary = "新增分类")
    @PostMapping
    public Result<EquipmentCategory> create(@Valid @RequestBody CategorySaveDTO dto) {
        return Result.success(categoryService.create(dto));
    }

    @Operation(summary = "修改分类")
    @PutMapping("/{id}")
    public Result<EquipmentCategory> update(@PathVariable Long id, @Valid @RequestBody CategorySaveDTO dto) {
        return Result.success(categoryService.update(id, dto));
    }

    @Operation(summary = "删除分类")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success();
    }
}
