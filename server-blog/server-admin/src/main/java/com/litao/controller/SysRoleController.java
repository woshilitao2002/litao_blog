package com.litao.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.litao.Result;
import com.litao.entity.SysRole;
import com.litao.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@SaCheckRole("admin")
@RestController
@RequestMapping("/sys/role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    @GetMapping("/list")
    public Result list() {
        return Result.sccuess(sysRoleService.list());
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.sccuess(sysRoleService.getById(id));
    }

    @SaCheckPermission("system:role:add")
    @PostMapping
    public Result add(@RequestBody SysRole role) {
        return sysRoleService.save(role) ? Result.sccuess("新增成功") : Result.error("新增失败");
    }

    @SaCheckPermission("system:role:edit")
    @PutMapping
    public Result update(@RequestBody SysRole role) {
        return sysRoleService.updateById(role) ? Result.sccuess("修改成功") : Result.error("修改失败");
    }

    @SaCheckPermission("system:role:delete")
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        return sysRoleService.removeById(id) ? Result.sccuess("删除成功") : Result.error("删除失败");
    }

    @GetMapping("/menuIds/{roleId}")
    public Result getMenuIds(@PathVariable Long roleId) {
        return Result.sccuess(sysRoleService.getMenuIdsByRoleId(roleId));
    }

    @SaCheckPermission("system:role:assign")
    @PostMapping("/assignMenus")
    public Result assignMenus(@RequestBody Map<String, Object> params) {
        Long roleId = Long.parseLong(params.get("roleId").toString());
        @SuppressWarnings("unchecked")
        List<Integer> rawIds = (List<Integer>) params.get("menuIds");
        List<Long> menuIds = rawIds.stream().map(Integer::longValue).toList();
        sysRoleService.assignMenus(roleId, menuIds);
        return Result.sccuess("分配成功");
    }
}
