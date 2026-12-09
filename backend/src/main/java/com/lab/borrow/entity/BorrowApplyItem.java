package com.lab.borrow.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("borrow_apply_item")
public class BorrowApplyItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long applyId;
    private Long equipmentId;
    private LocalDateTime returnTime;
}
