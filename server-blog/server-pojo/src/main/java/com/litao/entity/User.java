package com.litao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@TableName("`user`")
public class User {
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    @TableField("username")
    private String username;
    @TableField("password")
    private String password;
    @TableField("phone")
    private String phone;
    @TableField("sex")
    private Character sex;
    @TableField("avatar")
    private String avatar;
    @TableField("status")
    private Character status;
    @TableField("del_flag")
    private Character delFlag;
    @TableField("email")
    private String email;
    @TableField("create_time")
    private Date createTime;
    @TableField("update_time")
    private Date updateTime;

    // 非数据库字段，从 sys_role 关联查询
    @TableField(exist = false)
    private String roleCode;
    @TableField(exist = false)
    private String roleName;
    @TableField(exist = false)
    private Long roleId;
}
