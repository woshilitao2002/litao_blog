package com.litao.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.Result;
import com.litao.entity.BlogLink;
import com.litao.service.BlogLinkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 友链管理
 */
@RestController
@RequestMapping("/link")
public class BlogLinkController {

    @Autowired
    private BlogLinkService blogLinkService;

    // ==================== 前台公开接口 ====================

    /** 获取已通过的友链列表 */
    @GetMapping("/web/list")
    public Result webList() {
        LambdaQueryWrapper<BlogLink> qw = new LambdaQueryWrapper<>();
        qw.eq(BlogLink::getStatus, 1).orderByAsc(BlogLink::getSort);
        return Result.sccuess(blogLinkService.list(qw));
    }

    /** 用户端申请友链（无需登录，提交后待审核） */
    @PostMapping("/apply")
    public Result apply(@RequestBody BlogLink link) {
        if (link.getSiteName() == null || link.getSiteName().trim().isEmpty())
            return Result.error("网站名称不能为空");
        if (link.getUrl() == null || link.getUrl().trim().isEmpty())
            return Result.error("网站地址不能为空");
        link.setStatus(2); // 待审核
        link.setSort(0);
        blogLinkService.save(link);
        return Result.sccuess("申请已提交，等待审核");
    }

    // ==================== 后台管理接口 ====================

    /** 分页查询 */
    @SaCheckLogin
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<BlogLink> qw = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            qw.and(w -> w.like(BlogLink::getSiteName, keyword).or().like(BlogLink::getSiteDesc, keyword));
        }
        if (status != null && status != 0) qw.eq(BlogLink::getStatus, status);
        qw.orderByAsc(BlogLink::getStatus).orderByAsc(BlogLink::getSort);

        Page<BlogLink> result = blogLinkService.page(new Page<>(page, pageSize), qw);
        return Result.sccuess(result);
    }

    /** 新增 */
    @SaCheckLogin
    @SaCheckPermission("link:add")
    @PostMapping
    public Result add(@RequestBody BlogLink link) {
        return blogLinkService.save(link) ? Result.sccuess("新增成功") : Result.error("新增失败");
    }

    /** 编辑 */
    @SaCheckLogin
    @SaCheckPermission("link:edit")
    @PutMapping
    public Result update(@RequestBody BlogLink link) {
        return blogLinkService.updateById(link) ? Result.sccuess("修改成功") : Result.error("修改失败");
    }

    /** 删除 */
    @SaCheckLogin
    @SaCheckPermission("link:delete")
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        return blogLinkService.removeById(id) ? Result.sccuess("删除成功") : Result.error("删除失败");
    }

    /** 批量删除 */
    @SaCheckLogin
    @SaCheckPermission("link:delete")
    @DeleteMapping("/batch")
    public Result batchDelete(@RequestBody Map<String, List<Long>> params) {
        List<Long> ids = params.get("ids");
        if (ids == null || ids.isEmpty()) return Result.error("请选择友链");
        blogLinkService.removeByIds(ids);
        return Result.sccuess("删除成功");
    }

    /** 审核 */
    @SaCheckLogin
    @SaCheckPermission("link:edit")
    @PutMapping("/audit/{id}")
    public Result audit(@PathVariable Long id, @RequestParam Integer status) {
        BlogLink link = new BlogLink();
        link.setId(id);
        link.setStatus(status);
        return blogLinkService.updateById(link) ? Result.sccuess("操作成功") : Result.error("操作失败");
    }
}
