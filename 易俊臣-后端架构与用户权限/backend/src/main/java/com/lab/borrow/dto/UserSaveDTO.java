package com.lab.borrow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserSaveDTO {
    @NotBlank(message = "账号不能为空")
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String email;
    @NotBlank(message = "角色不能为空")
    private String role;
    private Integer status;
}
