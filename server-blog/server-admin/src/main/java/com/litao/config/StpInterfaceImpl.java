package com.litao.config;

import cn.dev33.satoken.stp.StpInterface;
import com.litao.mapper.SysRoleMapper;
import com.litao.mapper.SysMenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Sa-Token RBAC 权限加载
 * 从 sys_role / sys_user_role / sys_menu / sys_role_menu 四表查
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysMenuMapper sysMenuMapper;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return sysMenuMapper.selectPermsByUserId(Long.parseLong(loginId.toString()));
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return sysRoleMapper.selectRoleCodesByUserId(Long.parseLong(loginId.toString()));
    }
}
