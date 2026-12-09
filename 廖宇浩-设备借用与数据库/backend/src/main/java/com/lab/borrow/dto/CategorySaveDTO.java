package com.lab.borrow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CategorySaveDTO {
    @NotBlank(message = "分类名称不能为空")
    private String name;
    private Integer sort;
    private String remark;
}
