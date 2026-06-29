package com.litao.dto;

import com.litao.Page;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class UserDto extends Page {
    private String username;
    // 改为 String，用于 sys_role.role_code 匹配
    private String role;

}
