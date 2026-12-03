package com.lab.borrow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EquipmentSaveDTO {
    @NotBlank(message = "设备编号不能为空")
    private String code;
    @NotBlank(message = "设备名称不能为空")
    private String name;
    @NotNull(message = "分类不能为空")
    private Long categoryId;
    private String model;
    private String location;
    private Integer status;
    private String remark;
}
