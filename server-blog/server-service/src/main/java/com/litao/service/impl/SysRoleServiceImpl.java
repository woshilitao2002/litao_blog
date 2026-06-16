package com.litao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.litao.entity.SysRole;
import com.litao.entity.SysRoleMenu;
import com.litao.mapper.SysRoleMapper;
import com.litao.entity.SysMenu;
import com.litao.mapper.SysMenuMapper;
import com.litao.mapper.SysRoleMenuMapper;
import com.litao.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;
    @Autowired
    private SysMenuMapper sysMenuMapper;

    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return sysRoleMenuMapper.selectList(
                new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId)
        ).stream().map(SysRoleMenu::getMenuId).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        // 删除旧关联
        sysRoleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
        if (menuIds == null || menuIds.isEmpty()) return;

        // 补齐祖先节点
        Set<Long> allIds = new HashSet<>(menuIds);
        List<SysMenu> allMenus = sysMenuMapper.selectList(null);
        for (Long id : menuIds) {
            addAncestors(id, allMenus, allIds);
        }

        for (Long menuId : allIds) {
            SysRoleMenu rm = new SysRoleMenu();
            rm.setRoleId(roleId);
            rm.setMenuId(menuId);
            sysRoleMenuMapper.insert(rm);
        }
    }

    private void addAncestors(Long menuId, List<SysMenu> all, Set<Long> result) {
        SysMenu menu = all.stream().filter(m -> m.getId().equals(menuId)).findFirst().orElse(null);
        if (menu == null || menu.getParentId() == null || menu.getParentId() == 0) return;
        if (result.contains(menu.getParentId())) return;
        result.add(menu.getParentId());
        addAncestors(menu.getParentId(), all, result);
    }
}
