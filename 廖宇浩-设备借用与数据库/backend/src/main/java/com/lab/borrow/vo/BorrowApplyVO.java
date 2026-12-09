package com.lab.borrow.vo;

import com.lab.borrow.entity.BorrowApply;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 借用申请视图对象
 */
@Data
public class BorrowApplyVO {
    private Long id;
    private String applyNo;
    private Long userId;
    private String userName;
    private String reason;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status;
    private String statusText;
    private Long auditUser;
    private String auditUserName;
    private LocalDateTime auditTime;
    private String auditRemark;
    private LocalDateTime createTime;
    /** 是否逾期：在途单按约定日期判断，已归还单按实际归还日期判断 */
    private Boolean overdue;
    /** 逾期天数（未逾期为 0） */
    private Integer overdueDays;
    /** 设备列表 */
    private List<EquipmentVO> equipments;

    public static String statusText(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 0 -> "待审批";
            case 1 -> "已通过";
            case 2 -> "已驳回";
            case 3 -> "借用中";
            case 4 -> "已归还";
            default -> "未知";
        };
    }

    public static BorrowApplyVO from(BorrowApply a) {
        BorrowApplyVO vo = new BorrowApplyVO();
        vo.setId(a.getId());
        vo.setApplyNo(a.getApplyNo());
        vo.setUserId(a.getUserId());
        vo.setReason(a.getReason());
        vo.setStartDate(a.getStartDate());
        vo.setEndDate(a.getEndDate());
        vo.setStatus(a.getStatus());
        vo.setStatusText(statusText(a.getStatus()));
        vo.setAuditUser(a.getAuditUser());
        vo.setAuditTime(a.getAuditTime());
        vo.setAuditRemark(a.getAuditRemark());
        vo.setCreateTime(a.getCreateTime());
        return vo;
    }
}
