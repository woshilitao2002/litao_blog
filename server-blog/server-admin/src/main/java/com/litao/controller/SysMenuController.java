package com.litao.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.litao.Result;
import com.litao.entity.SysMenu;
import com.litao.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@SaCheckRole("admin")
@RestController
@RequestMapping("/sys/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    @GetMapping("/tree")
    public Result tree() {
        return Result.sccuess(sysMenuService.getMenuTree());
    }

    @GetMapping("/list")
    public Result list() {
        return Result.sccuess(sysMenuService.list());
    }

    @GetMapping("/userPerms")
    public Result userMenus() {
        Long userId = StpUtil.getLoginIdAsLong();
        return Result.sccuess(sysMenuService.getUserPerms(userId));
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.sccuess(sysMenuService.getById(id));
    }

    @SaCheckPermission("system:menu:add")
    @PostMapping
    public Result add(@RequestBody SysMenu menu) {
        return sysMenuService.save(menu) ? Result.sccuess("新增成功") : Result.error("新增失败");
    }

    @SaCheckPermission("system:menu:edit")
    @PutMapping
    public Result update(@RequestBody SysMenu menu) {
        return sysMenuService.updateById(menu) ? Result.sccuess("修改成功") : Result.error("修改失败");
    }

    @SaCheckPermission("system:menu:delete")
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        return sysMenuService.removeById(id) ? Result.sccuess("删除成功") : Result.error("删除失败");
    }
}
