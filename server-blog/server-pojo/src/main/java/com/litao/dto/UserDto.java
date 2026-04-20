package com.litao.dto;

import com.litao.Page;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class UserDto extends Page {
    private String username;
    private Character role;

}
