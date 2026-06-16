package com.litao.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.litao.Result;
import com.litao.entity.BlogMessage;
import com.litao.service.BlogMessageService;
import com.litao.utils.IpUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 留言板 - 用户端公开接口
 */
@Slf4j
@RestController
@RequestMapping("/message/web")
public class BlogMessageWebController {

    @Autowired
    private BlogMessageService blogMessageService;

    /** 获取最新留言列表（正常状态） */
    @GetMapping("/list")
    public Result list() {
        LambdaQueryWrapper<BlogMessage> qw = new LambdaQueryWrapper<>();
        qw.eq(BlogMessage::getStatus, 1).orderByDesc(BlogMessage::getId).last("LIMIT 200");
        List<BlogMessage> list = blogMessageService.list(qw);
        return Result.sccuess(list);
    }

    /** 用户发表留言（无需登录） */
    @PostMapping("/submit")
    public Result submit(@RequestBody BlogMessage message, HttpServletRequest request) {
        if (message.getMessage() == null || message.getMessage().trim().isEmpty())
            return Result.error("留言内容不能为空");
        if (message.getNickName() == null || message.getNickName().trim().isEmpty())
            message.setNickName("游客" + (System.currentTimeMillis() % 100000));

        String ip = IpUtils.getClientIP(request);
        message.setIp(ip);
        message.setStatus(1);
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());

        boolean ok = blogMessageService.save(message);
        log.info("用户 {} 发表留言: id={}", message.getNickName(), message.getId());
        return ok ? Result.sccuess(message) : Result.error("留言失败");
    }
}
