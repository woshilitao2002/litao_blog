package com.litao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.litao.entity.SysMenu;
import com.litao.mapper.SysMenuMapper;
import com.litao.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    @Override
    public List<SysMenu> getMenuTree() {
        List<SysMenu> all = list(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getStatus, "1").orderByAsc(SysMenu::getSort));
        return buildTree(all);
    }

    @Override
    public List<SysMenu> getUserMenuTree(Long userId) {
        List<SysMenu> userMenus = sysMenuMapper.selectMenusByUserId(userId);
        if (userMenus == null || userMenus.isEmpty()) return new ArrayList<>();

        List<SysMenu> allMenus = list(new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getStatus, "1"));
        Map<Long, SysMenu> menuMap = allMenus.stream()
                .collect(Collectors.toMap(SysMenu::getId, m -> m, (a, b) -> a));
        Set<Long> existingIds = userMenus.stream().map(SysMenu::getId).collect(Collectors.toSet());

        for (SysMenu menu : new ArrayList<>(userMenus)) {
            addAncestors(menu.getParentId(), menuMap, userMenus, existingIds);
        }
        return buildTree(userMenus.stream()
                .sorted(Comparator.comparingInt(SysMenu::getSort))
                .collect(Collectors.toList()));
    }

    private void addAncestors(Long pid, Map<Long, SysMenu> map, List<SysMenu> result, Set<Long> ids) {
        while (pid != null && pid != 0 && !ids.contains(pid)) {
            SysMenu parent = map.get(pid);
            if (parent == null) break;
            result.add(parent);
            ids.add(parent.getId());
            pid = parent.getParentId();
        }
    }

    @Override
    public List<String> getUserPerms(Long userId) {
        return sysMenuMapper.selectPermsByUserId(userId);
    }

    private List<SysMenu> buildTree(List<SysMenu> all) {
        Map<Long, List<SysMenu>> byParent = all.stream()
                .collect(Collectors.groupingBy(m -> m.getParentId() != null ? m.getParentId() : 0L));
        List<SysMenu> roots = byParent.getOrDefault(0L, Collections.emptyList());
        for (SysMenu root : all) {
            root.setChildren(byParent.getOrDefault(root.getId(), Collections.emptyList()));
        }
        return roots;
    }
}
