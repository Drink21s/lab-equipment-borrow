package com.lab.borrow.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.borrow.common.BizException;
import com.lab.borrow.common.PageResult;
import com.lab.borrow.common.RoleGuard;
import com.lab.borrow.dto.EquipmentSaveDTO;
import com.lab.borrow.entity.Equipment;
import com.lab.borrow.entity.EquipmentCategory;
import com.lab.borrow.mapper.EquipmentCategoryMapper;
import com.lab.borrow.mapper.EquipmentMapper;
import com.lab.borrow.vo.EquipmentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EquipmentService {

    private final EquipmentMapper equipmentMapper;
    private final EquipmentCategoryMapper categoryMapper;

    public PageResult<EquipmentVO> page(long page, long size, String keyword, Long categoryId, Integer status) {
        LambdaQueryWrapper<Equipment> w = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            w.and(q -> q.like(Equipment::getName, keyword).or().like(Equipment::getCode, keyword));
        }
        w.eq(categoryId != null, Equipment::getCategoryId, categoryId)
                .eq(status != null, Equipment::getStatus, status)
                .orderByAsc(Equipment::getCode);
        Page<Equipment> p = equipmentMapper.selectPage(new Page<>(page, size), w);
        List<EquipmentVO> vos = p.getRecords().stream()
                .map(e -> EquipmentVO.from(e, categoryName(e.getCategoryId())))
                .collect(Collectors.toList());
        return new PageResult<>(p.getTotal(), vos);
    }

    /** 学生端查询在库设备 */
    public List<EquipmentVO> listAvailable() {
        List<Equipment> list = equipmentMapper.selectList(new LambdaQueryWrapper<Equipment>()
                .eq(Equipment::getStatus, 0)
                .orderByAsc(Equipment::getCode));
        return list.stream()
                .map(e -> EquipmentVO.from(e, categoryName(e.getCategoryId())))
                .collect(Collectors.toList());
    }

    public EquipmentVO get(Long id) {
        Equipment e = equipmentMapper.selectById(id);
        if (e == null) {
            throw new BizException(400, "设备不存在");
        }
        return EquipmentVO.from(e, categoryName(e.getCategoryId()));
    }

    public Equipment create(EquipmentSaveDTO dto) {
        RoleGuard.requireAdmin();
        long count = equipmentMapper.selectCount(new LambdaQueryWrapper<Equipment>()
                .eq(Equipment::getCode, dto.getCode()));
        if (count > 0) {
            throw new BizException(400, "设备编号已存在");
        }
        Equipment e = new Equipment();
        apply(e, dto);
        if (e.getStatus() == null) e.setStatus(0);
        equipmentMapper.insert(e);
        return e;
    }

    public Equipment update(Long id, EquipmentSaveDTO dto) {
        RoleGuard.requireAdmin();
        Equipment e = equipmentMapper.selectById(id);
        if (e == null) {
            throw new BizException(400, "设备不存在");
        }
        // 编号不可修改
        e.setName(dto.getName());
        e.setCategoryId(dto.getCategoryId());
        e.setModel(dto.getModel());
        e.setLocation(dto.getLocation());
        e.setStatus(dto.getStatus());
        e.setRemark(dto.getRemark());
        equipmentMapper.updateById(e);
        return e;
    }

    public void updateStatus(Long id, Integer status) {
        RoleGuard.requireAdmin();
        Equipment e = equipmentMapper.selectById(id);
        if (e == null) {
            throw new BizException(400, "设备不存在");
        }
        e.setStatus(status);
        equipmentMapper.updateById(e);
    }

    public void scrap(Long id, String remark) {
        RoleGuard.requireAdmin();
        Equipment e = equipmentMapper.selectById(id);
        if (e == null) {
            throw new BizException(400, "设备不存在");
        }
        if (e.getStatus() != null && e.getStatus() == 1) {
            throw new BizException(400, "设备处于借出状态，不能报废");
        }
        e.setStatus(3);
        e.setRemark(remark);
        equipmentMapper.updateById(e);
    }

    public void delete(Long id) {
        RoleGuard.requireAdmin();
        Equipment e = equipmentMapper.selectById(id);
        if (e == null) {
            throw new BizException(400, "设备不存在");
        }
        if (e.getStatus() != null && e.getStatus() == 1) {
            throw new BizException(400, "设备处于借出状态，不能删除");
        }
        equipmentMapper.deleteById(id);
    }

    private void apply(Equipment e, EquipmentSaveDTO dto) {
        e.setCode(dto.getCode());
        e.setName(dto.getName());
        e.setCategoryId(dto.getCategoryId());
        e.setModel(dto.getModel());
        e.setLocation(dto.getLocation());
        e.setStatus(dto.getStatus());
        e.setRemark(dto.getRemark());
    }

    private String categoryName(Long categoryId) {
        if (categoryId == null) return null;
        EquipmentCategory c = categoryMapper.selectById(categoryId);
        return c == null ? null : c.getName();
    }

    /** 供统计等复用：返回 id -> 分类名 */
    public Map<Long, String> categoryNameMap() {
        return categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(EquipmentCategory::getId, EquipmentCategory::getName));
    }
}
