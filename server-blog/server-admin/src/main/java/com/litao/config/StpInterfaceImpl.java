package com.litao.config;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpUtil;
import com.litao.mapper.SysRoleMapper;
import com.litao.mapper.SysMenuMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.server.Session;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Sa-Token RBAC 权限加载
 * 从 sys_role / sys_user_role / sys_menu / sys_role_menu 四表查
 */
@Component
@Slf4j
public class StpInterfaceImpl implements StpInterface {
    private static final String CACHE_KEY_PERMISSIONS = "user_permissions";
    private static final String CACHE_KEY_ROLES = "user_roles";
    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysMenuMapper sysMenuMapper;
    /**
     * 获取权限列表（优先从 Session 缓存读取）
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        SaSession session = StpUtil.getSessionByLoginId(loginId);

        return session.get(CACHE_KEY_PERMISSIONS, ()->{
            log.debug("从数据库加载用户权限: userId={}", loginId);
            return sysMenuMapper.selectPermsByUserId(Long.parseLong(loginId.toString()));
        });
    }
    /**
     * 获取角色列表（优先从 Session 缓存读取）
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        SaSession session = StpUtil.getSessionByLoginId(loginId);

        return session.get(CACHE_KEY_ROLES, ()->{
            log.debug("从数据库加载用户角色: userId={}", loginId);
            return sysRoleMapper.selectRoleCodesByUserId(Long.parseLong(loginId.toString()));
        });

    }
}
