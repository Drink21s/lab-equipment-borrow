package com.lab.borrow.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.borrow.common.BizException;
import com.lab.borrow.common.RoleGuard;
import com.lab.borrow.dto.CategorySaveDTO;
import com.lab.borrow.entity.Equipment;
import com.lab.borrow.entity.EquipmentCategory;
import com.lab.borrow.mapper.EquipmentCategoryMapper;
import com.lab.borrow.mapper.EquipmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final EquipmentCategoryMapper categoryMapper;
    private final EquipmentMapper equipmentMapper;

    public List<EquipmentCategory> list() {
        return categoryMapper.selectList(new LambdaQueryWrapper<EquipmentCategory>()
                .orderByAsc(EquipmentCategory::getSort));
    }

    public EquipmentCategory create(CategorySaveDTO dto) {
        RoleGuard.requireAdmin();
        EquipmentCategory c = new EquipmentCategory();
        c.setName(dto.getName());
        c.setSort(dto.getSort() == null ? 0 : dto.getSort());
        c.setRemark(dto.getRemark());
        categoryMapper.insert(c);
        return c;
    }

    public EquipmentCategory update(Long id, CategorySaveDTO dto) {
        RoleGuard.requireAdmin();
        EquipmentCategory c = categoryMapper.selectById(id);
        if (c == null) {
            throw new BizException(400, "分类不存在");
        }
        c.setName(dto.getName());
        c.setSort(dto.getSort());
        c.setRemark(dto.getRemark());
        categoryMapper.updateById(c);
        return c;
    }

    public void delete(Long id) {
        RoleGuard.requireAdmin();
        long count = equipmentMapper.selectCount(new LambdaQueryWrapper<Equipment>()
                .eq(Equipment::getCategoryId, id));
        if (count > 0) {
            throw new BizException(400, "该分类下存在设备，无法删除");
        }
        categoryMapper.deleteById(id);
    }
}
