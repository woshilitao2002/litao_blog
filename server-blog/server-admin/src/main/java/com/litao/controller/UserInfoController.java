package com.litao.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.Result;
import com.litao.dto.UserDto;
import com.litao.dto.UserPasswordEditDto;
import com.litao.entity.SysRole;
import com.litao.entity.SysUserRole;
import com.litao.entity.User;
import com.litao.exception.GetUserInfoException;
import com.litao.exception.MinioConnectException;
import com.litao.exception.UsernameIsExistException;
import com.litao.mapper.SysUserRoleMapper;
import com.litao.mapper.SysRoleMapper;
import com.litao.mapper.UserMapper;
import com.litao.service.UserInfoService;
import com.litao.utils.MinioUtil;
import com.litao.utils.PasswordUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@RestController
@SaCheckRole("admin")
@RequestMapping("/user")
@Slf4j
public class UserInfoController {

    @Autowired private UserInfoService userInfoService;
    @Autowired private MinioUtil minioUtil;
    @Autowired private UserMapper userMapper;
    @Autowired private SysUserRoleMapper sysUserRoleMapper;
    @Autowired private SysRoleMapper sysRoleMapper;

    // 获取当前用户信息（含角色）
    @GetMapping("/info")
    public Result getUserInfo() {
        Integer userId = StpUtil.getLoginIdAsInt();
        User userInfo = userInfoService.getById(userId);
        if (userInfo == null) return Result.error("查询失败");
        userInfo.setPassword(null);

        // 查询角色信息
        SysUserRole ur = sysUserRoleMapper.selectOne(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId.longValue()));
        if (ur != null) {
            userInfo.setRoleId(ur.getRoleId());
            SysRole role = sysRoleMapper.selectById(ur.getRoleId());
            if (role != null) {
                userInfo.setRoleCode(role.getRoleCode());
                userInfo.setRoleName(role.getRoleName());
            }
        }
        return Result.sccuess(userInfo);
    }

    // 用户列表（联表查角色）
    @GetMapping("/getlist")
    public Result getUserList(UserDto dto) {
        Page<User> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        IPage<User> result = userMapper.selectUserPage(page, dto.getUsername(), dto.getRole());
        result.getRecords().forEach(u -> u.setPassword(null));
        return Result.sccuess(result);
    }

    @GetMapping("/{id}")
    public Result getUserById(@PathVariable Integer id) {
        User user = userInfoService.getById(id);
        if (user == null) throw new GetUserInfoException("用户id不存在");
        // 查询角色
        SysUserRole ur = sysUserRoleMapper.selectOne(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, id));
        user.setRoleId(ur != null ? ur.getRoleId() : null);
        user.setPassword("******");
        return Result.sccuess(user);
    }

    // 新增用户
    @SaCheckPermission("system:user:add")
    @PostMapping
    @Transactional
    public Result addUser(@RequestBody User user) {
        user.setCreateTime(new Date());
        user.setPassword(PasswordUtil.hashPassword(user.getPassword()));
        if (userInfoService.list(new QueryWrapper<User>().eq("username", user.getUsername())).size() > 0)
            throw new UsernameIsExistException("用户名已存在");
        userInfoService.save(user);

        // 保存角色关联
        if (user.getRoleId() != null) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(user.getId().longValue());
            ur.setRoleId(user.getRoleId());
            sysUserRoleMapper.insert(ur);
        }
        return Result.sccuess("新增成功");
    }

    // 修改用户
    @SaCheckPermission("system:user:edit")
    @PutMapping
    @Transactional
    public Result updateUser(@RequestBody User user) {
        User existing = userInfoService.getById(user.getId());
        if (existing == null) return Result.error("用户不存在");
        if (!existing.getUsername().equals(user.getUsername())
                && userInfoService.list(new QueryWrapper<User>().eq("username", user.getUsername())).size() > 0)
            throw new UsernameIsExistException("用户名已存在");

        user.setUpdateTime(new Date());
        userInfoService.update(null, new LambdaUpdateWrapper<User>()
                .eq(User::getId, user.getId())
                .set(User::getUsername, user.getUsername())
                .set(User::getSex, user.getSex())
                .set(User::getStatus, user.getStatus())
                .set(User::getUpdateTime, user.getUpdateTime()));

        // 更新角色关联
        sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, user.getId()));
        if (user.getRoleId() != null) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(user.getId().longValue());
            ur.setRoleId(user.getRoleId());
            sysUserRoleMapper.insert(ur);
        }
        return Result.sccuess("修改成功");
    }

    // 个人资料修改
    @PutMapping("/update")
    public Result userInfoUpdate(
            @RequestParam("id") Integer id, @RequestParam("username") String username,
            @RequestParam("phone") String phone, @RequestParam("sex") Character sex,
            @RequestParam("email") String email,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        try {
            Map<String, String> uploadResult = new HashMap<>();
            if (file != null && !file.isEmpty()) uploadResult = minioUtil.uploadFile(file);
            User user = new User();
            user.setId(id); user.setUsername(username); user.setPhone(phone);
            user.setSex(sex); user.setEmail(email); user.setUpdateTime(new Date());
            if (uploadResult.get("url") != null) user.setAvatar(uploadResult.get("url"));
            return userInfoService.updateById(user) ? Result.sccuess("修改成功") : Result.error("修改失败");
        } catch (MinioConnectException e) {
            User user = new User();
            user.setId(id); user.setUsername(username); user.setPhone(phone);
            user.setSex(sex); user.setEmail(email); user.setUpdateTime(new Date());
            userInfoService.updateById(user);
            return Result.error("个人信息修改成功，但头像更新失败");
        }
    }

    @SaCheckPermission("system:user:resetPwd")
    @PutMapping("/resetPassword")
    public Result resetPassword(@RequestBody User user) {
        User db = userInfoService.getById(user.getId());
        if (db == null) return Result.error("用户不存在");
        db.setPassword(PasswordUtil.hashPassword(user.getPassword()));
        return userInfoService.updateById(db) ? Result.sccuess("密码重置成功") : Result.error("重置失败");
    }

    @SaCheckPermission("system:user:delete")
    @DeleteMapping("/{id}")
    public Result deleteUser(@PathVariable Integer id) {
        User user = userInfoService.getById(id);
        if (user == null) return Result.error("删除异常");
        user.setDelFlag('1'); user.setUpdateTime(new Date());
        return userInfoService.updateById(user) ? Result.sccuess("删除成功") : Result.error("删除失败");
    }

    @SaCheckPermission("system:user:delete")
    @PutMapping("/{id}")
    public Result putUserE(@PathVariable Integer id) {
        User user = userInfoService.getById(id);
        if (user == null) return Result.error("恢复异常");
        user.setDelFlag('0'); user.setUpdateTime(new Date());
        return userInfoService.updateById(user) ? Result.sccuess("恢复成功") : Result.error("恢复失败");
    }

    @PutMapping("/update/passwordEdit")
    public Result updatePasswordEdit(@RequestBody UserPasswordEditDto dto) {
        User user = userInfoService.getById(dto.getId());
        if (!PasswordUtil.verifyPassword(dto.getOldPassword(), user.getPassword())) return Result.error("旧密码不正确");
        if (!dto.getConfirmPassword().equals(dto.getNewPassword())) return Result.error("两次密码不一致");
        user.setPassword(PasswordUtil.hashPassword(dto.getNewPassword()));
        return userInfoService.updateById(user) ? Result.sccuess("修改成功") : Result.error("修改失败");
    }
}
