package com.litao.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class LoginFormDto implements Serializable {
        @NotNull(message ="用户名不能为空" )
        private String username;
    @NotNull(message ="密码不能为空" )

    private String password;
    @NotNull(message ="验证码不能为空" )
    private String code;
    private String uuid;
}
