package com.lab.borrow.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.borrow.common.BizException;
import com.lab.borrow.common.PageResult;
import com.lab.borrow.common.RoleGuard;
import com.lab.borrow.config.UserContext;
import com.lab.borrow.dto.ApplySubmitDTO;
import com.lab.borrow.dto.AuditDTO;
import com.lab.borrow.entity.*;
import com.lab.borrow.mapper.*;
import com.lab.borrow.vo.BorrowApplyVO;
import com.lab.borrow.vo.EquipmentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BorrowService {

    private final BorrowApplyMapper applyMapper;
    private final BorrowApplyItemMapper itemMapper;
    private final EquipmentMapper equipmentMapper;
    private final EquipmentCategoryMapper categoryMapper;
    private final UserMapper userMapper;

    /**
     * 提交借用申请
     */
    @Transactional
    public Map<String, Object> submit(ApplySubmitDTO dto) {
        Long userId = UserContext.getUserId();
        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new BizException(400, "归还日期不能早于借用日期");
        }
        // 校验设备均为在库
        List<Equipment> equipments = equipmentMapper.selectBatchIds(dto.getEquipmentIds());
        for (Equipment e : equipments) {
            if (e.getStatus() == null || e.getStatus() != 0) {
                throw new BizException(400, "设备 " + e.getCode() + " 当前不可借，请重新选择");
            }
        }
        if (equipments.size() != dto.getEquipmentIds().size()) {
            throw new BizException(400, "部分设备不存在，请重新选择");
        }
        // 防止同一台设备被多张在途申请重复占用（设备状态与申请状态必须一致）
        List<Long> activeApplyIds = applyMapper.selectList(new LambdaQueryWrapper<BorrowApply>()
                        .in(BorrowApply::getStatus, List.of(0, 1, 3)))
                .stream().map(BorrowApply::getId).collect(Collectors.toList());
        if (!activeApplyIds.isEmpty()) {
            Set<Long> locked = new HashSet<>(itemMapper.selectList(
                    new LambdaQueryWrapper<BorrowApplyItem>().in(BorrowApplyItem::getApplyId, activeApplyIds))
                    .stream().map(BorrowApplyItem::getEquipmentId).collect(Collectors.toList()));
            for (Long equipmentId : dto.getEquipmentIds()) {
                if (locked.contains(equipmentId)) {
                    throw new BizException(400, "设备已被其他在途申请占用，请勿重复提交");
                }
            }
        }
        // 生成申请单号 BX + 日期 + 4 位序号
        BorrowApply apply = new BorrowApply();
        apply.setApplyNo(genApplyNo());
        apply.setUserId(userId);
        apply.setReason(dto.getReason());
        apply.setStartDate(dto.getStartDate());
        apply.setEndDate(dto.getEndDate());
        apply.setStatus(0);
        applyMapper.insert(apply);

        for (Long equipmentId : dto.getEquipmentIds()) {
            BorrowApplyItem item = new BorrowApplyItem();
            item.setApplyId(apply.getId());
            item.setEquipmentId(equipmentId);
            itemMapper.insert(item);
            // 设备锁定（状态改为借出，等待审批；驳回时恢复）
            Equipment e = equipmentMapper.selectById(equipmentId);
            e.setStatus(1);
            equipmentMapper.updateById(e);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("applyId", apply.getId());
        data.put("applyNo", apply.getApplyNo());
        return data;
    }

    /**
     * 我的申请（学生）
     */
    public PageResult<BorrowApplyVO> my(long page, long size, Integer status) {
        Long userId = UserContext.getUserId();
        LambdaQueryWrapper<BorrowApply> w = new LambdaQueryWrapper<>();
        w.eq(BorrowApply::getUserId, userId)
                .eq(status != null, BorrowApply::getStatus, status)
                .orderByDesc(BorrowApply::getCreateTime);
        Page<BorrowApply> p = applyMapper.selectPage(new Page<>(page, size), w);
        List<BorrowApplyVO> vos = p.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return new PageResult<>(p.getTotal(), vos);
    }

    /**
     * 待审批列表（管理员）
     */
    public PageResult<BorrowApplyVO> pending(long page, long size, String keyword) {
        LambdaQueryWrapper<BorrowApply> w = new LambdaQueryWrapper<>();
        w.eq(BorrowApply::getStatus, 0);
        if (StringUtils.hasText(keyword)) {
            w.and(q -> q.like(BorrowApply::getApplyNo, keyword));
        }
        w.orderByAsc(BorrowApply::getCreateTime);
        Page<BorrowApply> p = applyMapper.selectPage(new Page<>(page, size), w);
        List<BorrowApplyVO> vos = p.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return new PageResult<>(p.getTotal(), vos);
    }

    /**
     * 借用记录查询（学生看本人，管理员看全部）
     */
    public PageResult<BorrowApplyVO> records(long page, long size, String keyword, Integer status, Boolean overdue) {
        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        LambdaQueryWrapper<BorrowApply> w = new LambdaQueryWrapper<>();
        if ("STUDENT".equals(role)) {
            w.eq(BorrowApply::getUserId, userId);
        }
        if (StringUtils.hasText(keyword)) {
            w.and(q -> q.like(BorrowApply::getApplyNo, keyword));
        }
        w.eq(status != null, BorrowApply::getStatus, status);
        if (overdue != null) {
            // 在途单：约定日期早于今天；已归还单：实际归还日期晚于约定日期
            String cond = "(status IN (1,3) AND end_date < CURRENT_DATE()) OR "
                    + "(status = 4 AND id IN (SELECT apply_id FROM borrow_apply_item "
                    + "WHERE return_time IS NOT NULL AND CAST(return_time AS DATE) > end_date))";
            w.apply(overdue ? "(" + cond + ")" : "NOT (" + cond + ")");
        }
        w.orderByDesc(BorrowApply::getCreateTime);
        Page<BorrowApply> p = applyMapper.selectPage(new Page<>(page, size), w);
        List<BorrowApplyVO> vos = p.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return new PageResult<>(p.getTotal(), vos);
    }

    /**
     * 审批申请（通过 / 驳回）
     */
    @Transactional
    public void audit(Long id, AuditDTO dto) {
        RoleGuard.requireAdmin();
        BorrowApply apply = applyMapper.selectById(id);
        if (apply == null) {
            throw new BizException(400, "申请单不存在");
        }
        if (apply.getStatus() != 0) {
            throw new BizException(400, "该申请已处理，不能重复审批");
        }
        if (dto.getResult() == 1) {
            apply.setStatus(1);
        } else if (dto.getResult() == 2) {
            if (!StringUtils.hasText(dto.getRemark())) {
                throw new BizException(400, "驳回时必须填写理由");
            }
            apply.setStatus(2);
            // 驳回：解除设备锁定，恢复为在库
            List<BorrowApplyItem> items = itemMapper.selectList(
                    new LambdaQueryWrapper<BorrowApplyItem>().eq(BorrowApplyItem::getApplyId, id));
            for (BorrowApplyItem item : items) {
                Equipment e = equipmentMapper.selectById(item.getEquipmentId());
                if (e != null && e.getStatus() != null && e.getStatus() == 1) {
                    e.setStatus(0);
                    equipmentMapper.updateById(e);
                }
            }
        } else {
            throw new BizException(400, "审批结果不合法");
        }
        apply.setAuditUser(UserContext.getUserId());
        apply.setAuditTime(LocalDateTime.now());
        apply.setAuditRemark(dto.getRemark());
        applyMapper.updateById(apply);
    }

    /**
     * 领用登记（已通过 → 借用中）
     */
    @Transactional
    public void lend(Long id) {
        RoleGuard.requireAdmin();
        BorrowApply apply = applyMapper.selectById(id);
        if (apply == null) {
            throw new BizException(400, "申请单不存在");
        }
        if (apply.getStatus() != 1) {
            throw new BizException(400, "仅已通过的申请可领用");
        }
        apply.setStatus(3);
        applyMapper.updateById(apply);
        // 设备保持借出状态
    }

    /**
     * 归还登记（借用中 → 已归还）
     */
    @Transactional
    public void returnApply(Long id, List<Long> equipmentIds) {
        RoleGuard.requireAdmin();
        BorrowApply apply = applyMapper.selectById(id);
        if (apply == null) {
            throw new BizException(400, "申请单不存在");
        }
        if (apply.getStatus() != 3) {
            throw new BizException(400, "仅借用中的申请可归还");
        }
        List<BorrowApplyItem> items = itemMapper.selectList(
                new LambdaQueryWrapper<BorrowApplyItem>().eq(BorrowApplyItem::getApplyId, id));
        if (items.isEmpty()) {
            throw new BizException(400, "申请单没有设备明细，无法归还");
        }
        int returned = 0;
        for (BorrowApplyItem item : items) {
            // 未传 equipmentIds 表示整单归还；传入时只归还勾选的明细
            if (equipmentIds != null && !equipmentIds.contains(item.getEquipmentId())) {
                continue;
            }
            if (item.getReturnTime() != null) {
                continue; // 幂等：已归还的明细不重复登记
            }
            Equipment e = equipmentMapper.selectById(item.getEquipmentId());
            if (e != null && e.getStatus() != null && e.getStatus() == 1) {
                e.setStatus(0);
                equipmentMapper.updateById(e);
            }
            item.setReturnTime(LocalDateTime.now());
            itemMapper.updateById(item);
            returned++;
        }
        if (returned == 0) {
            throw new BizException(400, "没有可归还的设备明细");
        }
        // 只有全部明细归还后才把申请单置为已归还，否则保持“借用中”
        if (items.stream().allMatch(it -> it.getReturnTime() != null)) {
            apply.setStatus(4);
            applyMapper.updateById(apply);
        }
    }

    /**
     * 使用率统计：按分类统计借用次数
     */
    public List<Map<String, Object>> usage(Long categoryId, Integer year) {
        LambdaQueryWrapper<BorrowApplyItem> itemW = new LambdaQueryWrapper<>();
        LambdaQueryWrapper<BorrowApply> applyW = new LambdaQueryWrapper<>();
        applyW.ge(BorrowApply::getStatus, 1); // 至少审批通过
        if (year != null) {
            applyW.ge(BorrowApply::getCreateTime, LocalDateTime.of(year, 1, 1, 0, 0));
            applyW.lt(BorrowApply::getCreateTime, LocalDateTime.of(year + 1, 1, 1, 0, 0));
        }
        List<BorrowApply> applies = applyMapper.selectList(applyW);
        List<Long> applyIds = applies.stream().map(BorrowApply::getId).collect(Collectors.toList());
        if (applyIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<BorrowApplyItem> items = itemMapper.selectList(
                new LambdaQueryWrapper<BorrowApplyItem>().in(BorrowApplyItem::getApplyId, applyIds));

        // 设备 -> 分类 -> 计数
        Map<Long, Long> categoryCount = new HashMap<>();
        for (BorrowApplyItem item : items) {
            Equipment e = equipmentMapper.selectById(item.getEquipmentId());
            if (e == null) continue;
            if (categoryId != null && !e.getCategoryId().equals(categoryId)) continue;
            categoryCount.merge(e.getCategoryId(), 1L, Long::sum);
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Long, Long> entry : categoryCount.entrySet()) {
            EquipmentCategory c = categoryMapper.selectById(entry.getKey());
            Map<String, Object> m = new HashMap<>();
            m.put("categoryId", entry.getKey());
            m.put("categoryName", c == null ? "未知" : c.getName());
            m.put("count", entry.getValue());
            result.add(m);
        }
        return result;
    }

    private BorrowApplyVO toVO(BorrowApply a) {
        BorrowApplyVO vo = BorrowApplyVO.from(a);
        User u = userMapper.selectById(a.getUserId());
        vo.setUserName(u == null ? null : u.getRealName());
        if (a.getAuditUser() != null) {
            User au = userMapper.selectById(a.getAuditUser());
            vo.setAuditUserName(au == null ? null : au.getRealName());
        }
        // 设备列表
        List<BorrowApplyItem> items = itemMapper.selectList(
                new LambdaQueryWrapper<BorrowApplyItem>().eq(BorrowApplyItem::getApplyId, a.getId()));
        // 逾期判断：在途单按约定日期与今天比较；已归还单按实际归还日期与约定日期比较
        boolean overdue = false;
        int overdueDays = 0;
        if (a.getEndDate() != null) {
            LocalDate ref = null;
            if (a.getStatus() == 1 || a.getStatus() == 3) {
                ref = LocalDate.now();
            } else if (a.getStatus() == 4) {
                ref = items.stream().map(BorrowApplyItem::getReturnTime)
                        .filter(Objects::nonNull)
                        .max(LocalDateTime::compareTo)
                        .map(LocalDateTime::toLocalDate)
                        .orElse(null);
            }
            if (ref != null && ref.isAfter(a.getEndDate())) {
                overdue = true;
                overdueDays = (int) ChronoUnit.DAYS.between(a.getEndDate(), ref);
            }
        }
        vo.setOverdue(overdue);
        vo.setOverdueDays(overdueDays);
        List<EquipmentVO> eqs = items.stream().map(it -> {
            Equipment e = equipmentMapper.selectById(it.getEquipmentId());
            if (e == null) return null;
            EquipmentCategory c = categoryMapper.selectById(e.getCategoryId());
            return EquipmentVO.from(e, c == null ? null : c.getName());
        }).filter(x -> x != null).collect(Collectors.toList());
        vo.setEquipments(eqs);
        return vo;
    }

    private String genApplyNo() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = applyMapper.selectCount(new LambdaQueryWrapper<BorrowApply>()
                .likeRight(BorrowApply::getApplyNo, "BX" + date));
        return "BX" + date + String.format("%04d", count + 1);
    }
}
