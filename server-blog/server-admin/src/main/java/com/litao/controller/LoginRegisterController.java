package com.litao.controller;

import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.litao.Result;
import com.litao.annotation.Idempotent;
import com.litao.annotation.RateLimiter;
import com.litao.entity.User;
import com.litao.mapper.LogregisterMapper;
import com.litao.mapper.SysMenuMapper;
import com.litao.mapper.SysRoleMapper;
import com.litao.service.LoginRegisterService;
import com.litao.utils.PasswordUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.TimeUnit;

@RestController
@Slf4j
public class LoginRegisterController {

    @Autowired private LoginRegisterService loginRegisterServices;
    @Autowired private SysRoleMapper sysRoleMapper;
    @Autowired private SysMenuMapper sysMenuMapper;
    @Autowired private LogregisterMapper logregisterMapper;

    /** 登录（兼容旧路径 /login） */
    @RateLimiter(max = 10, time = 1, timeUnit = TimeUnit.MINUTES, message = "登录过于频繁，请1分钟后再试")
    @Idempotent(timeout = 2, message = "正在登录中，请勿重复点击")
    @PostMapping("/login")
    public Result login(@RequestBody User user) {
        return loginNoCode(user);
    }

    /** 登录（无验证码） */
    @RateLimiter(max = 10, time = 1, timeUnit = TimeUnit.MINUTES, message = "登录过于频繁，请1分钟后再试")
    @Idempotent(timeout = 2, message = "正在登录中，请勿重复点击")
    @PostMapping("/login/noCode")
    public Result loginNoCode(@RequestBody User user) {
        User loginUser = loginRegisterServices.loginNoCode(user);
        if (loginUser == null) return Result.error("用户名或密码错误");

        StpUtil.login(loginUser.getId(),
                SaLoginModel.create().setTimeout(30L * 24 * 60 * 60));

        List<String> roles = sysRoleMapper.selectRoleCodesByUserId(loginUser.getId().longValue());
        List<String> permissions = sysMenuMapper.selectPermsByUserId(loginUser.getId().longValue());

        Map<String, Object> userInfo = new LinkedHashMap<>();
        userInfo.put("id", loginUser.getId());
        userInfo.put("username", loginUser.getUsername());
        userInfo.put("nickname", loginUser.getUsername());
        userInfo.put("avatar", loginUser.getAvatar());

        return Result.sccuess("登录成功")
                .put("token", StpUtil.getTokenValue())
                .put("tokenName", StpUtil.getTokenName())
                .put("user", userInfo)
                .put("roles", roles)
                .put("permissions", permissions);
    }

    /** 用户注册（IP限流：5分钟内最多3次，防重复提交3秒） */
    @RateLimiter(max = 3, time = 5, timeUnit = TimeUnit.MINUTES, message = "注册过于频繁，请5分钟后再试")
    @Idempotent(timeout = 3, message = "正在注册中，请勿重复点击")
    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty())
            return Result.error("用户名不能为空");
        if (user.getPassword() == null || user.getPassword().length() < 6)
            return Result.error("密码至少6位");

        if (logregisterMapper.selectCount(
                new QueryWrapper<User>().eq("username", user.getUsername())) > 0)
            return Result.error("用户名已存在");

        user.setPassword(PasswordUtil.hashPassword(user.getPassword()));
        user.setStatus('1');
        user.setDelFlag('0');
        user.setRoleId(2L);
        user.setCreateTime(new Date());
        logregisterMapper.insert(user);

        return Result.sccuess("注册成功");
    }

    /** 退出 */
    @GetMapping("/logout")
    public Result logout() {
        StpUtil.logout();
        return Result.sccuess("退出成功");
    }
}
