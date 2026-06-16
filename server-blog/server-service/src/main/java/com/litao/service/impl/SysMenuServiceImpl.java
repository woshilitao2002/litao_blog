package com.litao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.litao.entity.SysMenu;
import com.litao.mapper.SysMenuMapper;
import com.litao.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    @Override
    public List<SysMenu> getMenuTree() {
        List<SysMenu> all = list(new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getStatus, "1").orderByAsc(SysMenu::getSort));
        return buildTree(all);
    }

    @Override
    public List<SysMenu> getUserMenuTree(Long userId) {
        List<SysMenu> userMenus = sysMenuMapper.selectMenusByUserId(userId);
        if (userMenus == null || userMenus.isEmpty()) return new ArrayList<>();

        // 自动补齐祖先节点（防止只勾选按钮级权限后父级目录丢失）
        List<SysMenu> allMenus = list(new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getStatus, "1"));
        java.util.Set<Long> existingIds = userMenus.stream().map(SysMenu::getId).collect(Collectors.toSet());
        for (SysMenu menu : new ArrayList<>(userMenus)) {
            addAncestors(menu.getParentId(), allMenus, userMenus, existingIds);
        }

        return buildTree(userMenus.stream()
                .filter(m -> "1".equals(m.getStatus()))
                .sorted((a, b) -> a.getSort() - b.getSort())
                .collect(Collectors.toList()));
    }

    /** 递归补齐父级菜单 */
    private void addAncestors(Long parentId, List<SysMenu> all, List<SysMenu> result, java.util.Set<Long> existingIds) {
        if (parentId == null || parentId == 0) return;
        if (existingIds.contains(parentId)) return;
        SysMenu parent = all.stream().filter(m -> m.getId().equals(parentId)).findFirst().orElse(null);
        if (parent == null) return;
        result.add(parent);
        existingIds.add(parent.getId());
        addAncestors(parent.getParentId(), all, result, existingIds);
    }

    @Override
    public List<String> getUserPerms(Long userId) {
        return sysMenuMapper.selectPermsByUserId(userId);
    }

    private List<SysMenu> buildTree(List<SysMenu> all) {
        List<SysMenu> roots = all.stream().filter(m -> m.getParentId() == 0).collect(Collectors.toList());
        for (SysMenu root : roots) {
            root.setChildren(getChildren(root.getId(), all));
        }
        return roots;
    }

    private List<SysMenu> getChildren(Long parentId, List<SysMenu> all) {
        List<SysMenu> children = all.stream().filter(m -> parentId.equals(m.getParentId())).collect(Collectors.toList());
        for (SysMenu child : children) {
            child.setChildren(getChildren(child.getId(), all));
        }
        return children;
    }
}
