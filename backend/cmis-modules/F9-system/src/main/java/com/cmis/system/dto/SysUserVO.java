package com.cmis.system.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SysUserVO {
    private Long id;
    private String username;
    private String realName;
    private String phone;
    private String email;
    private Boolean enabled;
    private List<String> roles;
    private LocalDateTime createTime;
}