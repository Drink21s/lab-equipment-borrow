package com.lab.borrow.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("borrow_apply")
public class BorrowApply {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String applyNo;
    private Long userId;
    private String reason;
    private LocalDate startDate;
    private LocalDate endDate;
    /** 0 待审批 1 已通过 2 已驳回 3 借用中 4 已归还 */
    private Integer status;
    private Long auditUser;
    private LocalDateTime auditTime;
    private String auditRemark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
