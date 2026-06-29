package com.litao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.litao.entity.SysMenu;
import java.util.List;

public interface SysMenuService extends IService<SysMenu> {
    List<SysMenu> getMenuTree();
    List<SysMenu> getUserMenuTree(Long userId);
    List<String> getUserPerms(Long userId);
}
