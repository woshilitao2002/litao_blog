package com.litao.controller;

import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.litao.Result;
import com.litao.annotation.Idempotent;
import com.litao.annotation.RateLimiter;
import com.litao.entity.SysUserRole;
import com.litao.entity.User;
import com.litao.mapper.LogregisterMapper;
import com.litao.mapper.SysMenuMapper;
import com.litao.mapper.SysRoleMapper;
import com.litao.mapper.SysUserRoleMapper;
import com.litao.service.LoginRegisterService;
import jakarta.servlet.http.HttpServletRequest;
import com.litao.utils.IpUtils;
import com.litao.utils.PasswordUtil;
import com.litao.utils.RedisUtils;
import com.litao.vo.OnlineUserVO;
import com.litao.vo.LoginFormDto;
import com.litao.listener.OnlineUserListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
    @Autowired private SysUserRoleMapper sysUserRoleMapper;
    @Autowired private LogregisterMapper logregisterMapper;

    @Autowired
    private RedisUtils redisUtils;

    /** 登录（管理端，需验证码） */
    @RateLimiter(max = 10, time = 1, timeUnit = TimeUnit.MINUTES, message = "登录过于频繁，请1分钟后再试")
    @Idempotent(timeout = 2, message = "正在登录中，请勿重复点击")
    @PostMapping("/login")
    public Result login(@RequestBody LoginFormDto dto, HttpServletRequest request) {
        if (dto.getUuid() == null || dto.getUuid().isEmpty())
            return Result.error("验证码已过期，请刷新后重试");
        try {
            String cached = (String) redisUtils.get(dto.getUuid());
            if (cached == null) return Result.error("验证码已过期，请刷新");
            if (!cached.equalsIgnoreCase(dto.getCode())) return Result.error("验证码错误");
            redisUtils.delete(dto.getUuid());
        } catch (Exception e) {
            return Result.error("验证码验证失败，请刷新后重试");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        return doLogin(user, request);
    }

    /** 登录（用户端，无验证码） */
    @RateLimiter(max = 10, time = 1, timeUnit = TimeUnit.MINUTES, message = "登录过于频繁，请1分钟后再试")
    @Idempotent(timeout = 2, message = "正在登录中，请勿重复点击")
    @PostMapping("/login/noCode")
    public Result loginNoCode(@RequestBody User user, HttpServletRequest request) {
        return doLogin(user, request);
    }

    /** 统一登录逻辑 */
    private Result doLogin(User user, HttpServletRequest request) {
        User loginUser = loginRegisterServices.loginNoCode(user);
        if (loginUser == null) return Result.error("用户名或密码错误");

        StpUtil.login(loginUser.getId(),
                SaLoginModel.create()
                        .setTimeout(30L * 24 * 60 * 60));

        // 加入在线用户列表
        OnlineUserVO online = new OnlineUserVO();
        online.setUserId(loginUser.getId().longValue());
        online.setUsername(loginUser.getUsername());
        online.setToken(StpUtil.getTokenValue());
        online.setIp(IpUtils.getClientIP(request));
        online.setLoginTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        String ua = request.getHeader("User-Agent");
        if (ua != null) {
            online.setBrowser(parseBrowser(ua));
            online.setOs(parseOs(ua));
        }
        OnlineUserListener.addUser(online);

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
        user.setCreateTime(new Date());
        logregisterMapper.insert(user);

        // 分配普通用户角色
        SysUserRole ur = new SysUserRole();
        ur.setUserId(user.getId().longValue());
        ur.setRoleId(2L);
        sysUserRoleMapper.insert(ur);

        return Result.sccuess("注册成功");
    }

    /** 退出 */
    @GetMapping("/logout")
    public Result logout() {
        OnlineUserListener.removeUser(StpUtil.getLoginIdAsLong());
        StpUtil.logout();
        return Result.sccuess("退出成功");
    }

    private static String parseBrowser(String ua) {
        if (ua == null) return "Unknown";
        if (ua.contains("Edg/")) return "Edge";
        if (ua.contains("Chrome")) return "Chrome";
        if (ua.contains("Firefox")) return "Firefox";
        if (ua.contains("Safari")) return "Safari";
        return "Unknown";
    }

    private static String parseOs(String ua) {
        if (ua == null) return "Unknown";
        if (ua.contains("Windows")) return "Windows";
        if (ua.contains("Mac")) return "MacOS";
        if (ua.contains("Linux")) return "Linux";
        if (ua.contains("Android")) return "Android";
        if (ua.contains("iPhone") || ua.contains("iPad")) return "iOS";
        return "Unknown";
    }
}
