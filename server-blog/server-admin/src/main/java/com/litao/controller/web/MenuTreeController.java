package com.litao.controller.web;

import cn.dev33.satoken.stp.StpUtil;
import com.litao.Result;
import com.litao.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 当前用户菜单树（无需 admin 角色，所有登录用户可调用）
 */
@RestController
public class MenuTreeController {

    @Autowired
    private SysMenuService sysMenuService;

    @GetMapping("/menu/userTree")
    public Result userMenuTree() {
        return Result.sccuess(sysMenuService.getUserMenuTree(StpUtil.getLoginIdAsLong()));
    }
}
