package com.litao.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserPasswordEditDto {
    private Integer id;
    private String oldPassword;
    private String newPassword;
    private String confirmPassword;
}
