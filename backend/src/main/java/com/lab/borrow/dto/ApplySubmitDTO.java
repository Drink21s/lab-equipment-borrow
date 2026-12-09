package com.lab.borrow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class ApplySubmitDTO {
    @NotEmpty(message = "请至少选择一台设备")
    private List<Long> equipmentIds;
    @NotBlank(message = "借用事由不能为空")
    private String reason;
    @NotNull(message = "借用开始日期不能为空")
    private LocalDate startDate;
    @NotNull(message = "归还日期不能为空")
    private LocalDate endDate;
}
