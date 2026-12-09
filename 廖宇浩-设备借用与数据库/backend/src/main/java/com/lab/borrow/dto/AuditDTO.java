package com.lab.borrow.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AuditDTO {
    /** 1 通过 2 驳回 */
    @NotNull(message = "审批结果不能为空")
    private Integer result;
    private String remark;
}
