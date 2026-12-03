package com.lab.borrow.vo;

import com.lab.borrow.entity.Equipment;
import lombok.Data;

/**
 * 设备视图对象（附分类名称）
 */
@Data
public class EquipmentVO {
    private Long id;
    private String code;
    private String name;
    private Long categoryId;
    private String categoryName;
    private String model;
    private String location;
    private Integer status;
    private String statusText;
    private String remark;

    public static EquipmentVO from(Equipment e, String categoryName) {
        EquipmentVO vo = new EquipmentVO();
        vo.setId(e.getId());
        vo.setCode(e.getCode());
        vo.setName(e.getName());
        vo.setCategoryId(e.getCategoryId());
        vo.setCategoryName(categoryName);
        vo.setModel(e.getModel());
        vo.setLocation(e.getLocation());
        vo.setStatus(e.getStatus());
        vo.setStatusText(statusText(e.getStatus()));
        vo.setRemark(e.getRemark());
        return vo;
    }

    public static String statusText(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 0 -> "在库";
            case 1 -> "借出";
            case 2 -> "维修";
            case 3 -> "报废";
            default -> "未知";
        };
    }
}
