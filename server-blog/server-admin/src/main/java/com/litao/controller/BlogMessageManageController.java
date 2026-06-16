package com.litao.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.Result;
import com.litao.entity.BlogMessage;
import com.litao.service.BlogMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 留言板管理后台
 */
@RestController
@RequestMapping("/message")
@SaCheckLogin
public class BlogMessageManageController {

    @Autowired
    private BlogMessageService blogMessageService;

    /**
     * 分页查询留言
     */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "5") Integer pageSize,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String startDate,
                       @RequestParam(required = false) String endDate) {
        LambdaQueryWrapper<BlogMessage> qw = new LambdaQueryWrapper<>();
        qw.eq(BlogMessage::getStatus, 1);
        if (keyword != null && !keyword.isEmpty()) {
            qw.like(BlogMessage::getMessage, keyword)
              .or().like(BlogMessage::getNickName, keyword);
        }
        if (startDate != null && !startDate.isEmpty()) qw.ge(BlogMessage::getCreatedAt, startDate);
        if (endDate != null && !endDate.isEmpty()) qw.le(BlogMessage::getUpdatedAt, endDate + " 23:59:59");
        qw.orderByDesc(BlogMessage::getId);

        Page<BlogMessage> result = blogMessageService.page(new Page<>(page, pageSize), qw);
        return Result.sccuess(result);
    }

    /**
     * 批量删除（软删除，status=3）
     */
    @SaCheckPermission("message:delete")
    @DeleteMapping("/batch")
    public Result batchDelete(@RequestBody Map<String, List<Long>> params) {
        List<Long> ids = params.get("ids");
        if (ids == null || ids.isEmpty()) return Result.error("请选择留言");
        for (Long id : ids) {
            BlogMessage m = new BlogMessage();
            m.setId(id);
            m.setStatus(3);
            m.setUpdatedAt(new Date().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime());
            blogMessageService.updateById(m);
        }
        return Result.sccuess("删除成功");
    }

    /**
     * 隐藏/显示
     */
    @PutMapping("/toggle/{id}")
    public Result toggle(@PathVariable Long id, @RequestParam Integer status) {
        BlogMessage m = new BlogMessage();
        m.setId(id);
        m.setStatus(status);
        m.setUpdatedAt(new Date().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime());
        return blogMessageService.updateById(m) ? Result.sccuess("操作成功") : Result.error("操作失败");
    }

    /**
     * 统计
     */
    @GetMapping("/count")
    public Result count() {
        long total = blogMessageService.count(new LambdaQueryWrapper<BlogMessage>().eq(BlogMessage::getStatus, 1));
        return Result.sccuess(total);
    }
}
