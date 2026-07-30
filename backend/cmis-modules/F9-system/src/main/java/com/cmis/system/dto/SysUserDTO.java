package com.cmis.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class SysUserDTO {

    private Long id;

    @NotBlank
    private String username;

    private String password;  // 新增时必填

    private String realName;
    private String phone;
    private String email;
    private Boolean enabled = true;

    private List<String> roleIds;
}