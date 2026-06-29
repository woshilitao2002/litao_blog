package com.litao.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.litao.Result;
import com.litao.entity.*;
import com.litao.listener.OnlineUserListener;
import com.litao.service.ArticleService;
import com.litao.service.CommentService;
import com.litao.service.SysMenuService;
import com.litao.service.SysRoleService;
import com.litao.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 仪表盘数据聚合接口
 */
@RestController
@RequestMapping("/dashboard")
@SaCheckLogin
public class DashboardController {

    @Autowired private ArticleService articleService;
    @Autowired private UserInfoService userInfoService;
    @Autowired private SysRoleService sysRoleService;
    @Autowired private SysMenuService sysMenuService;
    @Autowired private CommentService commentService;

    /**
     * 首页核心统计数据
     */
    @GetMapping("/stats")
    public Result stats() {
        Map<String, Object> data = new LinkedHashMap<>();

        long userCount = userInfoService.count();
        data.put("userCount", userCount);

        long roleCount = sysRoleService.count();
        data.put("roleCount", roleCount);

        long menuCount = sysMenuService.count();
        data.put("menuCount", menuCount);

        long permCount = sysMenuService.count(
            new LambdaQueryWrapper<SysMenu>().isNotNull(SysMenu::getPerms));
        data.put("permCount", permCount);

        long articleCount = articleService.count();
        data.put("articleCount", articleCount);

        long commentCount = commentService.count();
        data.put("commentCount", commentCount);
        data.put("messageCount", commentCount);

        int onlineCount = OnlineUserListener.getOnlineUsers().size();
        data.put("onlineCount", onlineCount);

        return Result.sccuess(data);
    }

    /**
     * 当前登录用户信息
     */
    @GetMapping("/userInfo")
    public Result userInfo() {
        Integer userId = StpUtil.getLoginIdAsInt();
        User user = userInfoService.getById(userId);
        if (user != null) user.setPassword(null);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", user);
        data.put("currentTime",
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        data.put("currentDate",
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy年M月d日 EEEE", java.util.Locale.CHINA)));

        return Result.sccuess(data);
    }

    /**
     * 快捷入口菜单
     */
    @GetMapping("/shortcuts")
    public Result shortcuts() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(createShortcut("用户管理", "system:user:list", "UserFilled", "#10b981"));
        list.add(createShortcut("角色管理", "system:role:list", "User", "#3b82f6"));
        list.add(createShortcut("菜单管理", "system:menu:list", "Menu", "#f59e0b"));
        list.add(createShortcut("文章管理", "article:list", "Menu", "#ec4899"));
        list.add(createShortcut("评论管理", "comment:list", "Monitor", "#8b5cf6"));
        list.add(createShortcut("系统配置", "site:manage", "Setting", "#06b6d4"));
        return Result.sccuess(list);
    }

    private Map<String, Object> createShortcut(String name, String perm, String icon, String color) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("perm", perm);
        m.put("icon", icon);
        m.put("color", color);
        return m;
    }

    /**
     * 更新日志
     */
    @GetMapping("/changelog")
    public Result changelog() {
        List<Map<String, Object>> list = new ArrayList<>();
        Map<String, Object> v1 = new LinkedHashMap<>();
        v1.put("version", "v1.0.7");
        v1.put("date", "2026-06-15");
        v1.put("items", Arrays.asList(
            "新增仪表盘首页，支持数据可视化展示",
            "优化侧边栏菜单样式，支持暗黑模式",
            "重构权限控制系统，支持按钮级权限",
            "新增动态路由加载，支持菜单配置化",
            "修复移动端适配问题"
        ));
        list.add(v1);

        Map<String, Object> v2 = new LinkedHashMap<>();
        v2.put("version", "v1.0.6");
        v2.put("date", "2026-06-01");
        v2.put("items", Arrays.asList(
            "新增文章编辑功能",
            "优化文件上传组件",
            "修复已知Bug"
        ));
        list.add(v2);
        return Result.sccuess(list);
    }

    /**
     * 系统信息
     */
    @GetMapping("/sysInfo")
    public Result sysInfo() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("name", "李韬博客管理系统");
        data.put("version", "v1.0.7");
        data.put("frontend", "Vue 3.4 + Element Plus");
        data.put("backend", "Spring Boot 3.2");
        data.put("database", "MySQL 8.0");
        data.put("jdk", System.getProperty("java.version"));
        return Result.sccuess(data);
    }
}
