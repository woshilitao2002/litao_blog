package com.litao.controller;


import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.dto.BlogTalkDto;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.entity.BlogTalk;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.service.BlogTalkService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.vo.BlogTalkVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.Result;
import lombok.extern.slf4j.Slf4j;
import cn.dev33.satoken.annotation.SaCheckRole;
import org.springframework.beans.factory.annotation.Autowired;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * 说说Controller
 */
@RestController
@SaCheckRole("admin")
@RequestMapping("/talk")
@Slf4j
public class BlogTalkController {

    @Autowired
    private BlogTalkService blogTalkService;

    /**
     * 发布说说
     * @param blogTalkDto 说说数据
     * @return 发布结果
     */
    @PostMapping("/publish")
    public Result publishTalk(@Valid @RequestBody BlogTalkDto blogTalkDto) {
        boolean result = blogTalkService.publishTalk(blogTalkDto);
        return result ? Result.sccuess("发布成功") : Result.error("发布失败");
    }

    /**
     * 获取说说列表
     * @param page 分页参数
     * @param status 状态：1-公开，2-私密，3-回收站
     * @return 说说列表
     */
    @GetMapping("/list")
    public Result getTalkList(Page<BlogTalk> page,
                              @RequestParam(required = false) Integer status) {
        Page<BlogTalkVo> talkList = blogTalkService.getTalkList(page, status);
        return Result.sccuess(talkList);
    }

    /**
     * 更新说说状态
     * @param id 说说ID
     * @param status 状态
     * @return 更新结果
     */
    @PutMapping("/status/{id}")
    public Result updateTalkStatus(@PathVariable @NotNull(message = "说说ID不能为空") Integer id,
                                         @RequestParam @NotNull(message = "状态不能为空") Integer status) {
        boolean result = blogTalkService.updateTalkStatus(id, status);
        return result ? Result.sccuess("更新成功") : Result.error("更新失败");
    }

    /**
     * 更新置顶状态
     * @param id 说说ID
     * @param isTop 是否置顶
     * @return 更新结果
     */
    @PutMapping("/top/{id}")
    public Result updateTopStatus(@PathVariable @NotNull(message = "说说ID不能为空") Integer id,
                                        @RequestParam @NotNull(message = "置顶状态不能为空") Integer isTop) {
        boolean result = blogTalkService.updateTopStatus(id, isTop);
        return result ? Result.sccuess("更新成功") : Result.error("更新失败");
    }

    /**
     * 删除说说
     * @param id 说说ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result deleteTalk(@PathVariable @NotNull(message = "说说ID不能为空") Integer id) {
        boolean result = blogTalkService.deleteTalk(id);
        return result ? Result.sccuess("删除成功") : Result.error("删除失败");
    }
    
    /**
     * 更新说说
     * @param id 说说ID
     * @param blogTalkDto 说说数据
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public Result updateTalk(@PathVariable @NotNull(message = "说说ID不能为空") Integer id,
                            @Valid @RequestBody BlogTalkDto blogTalkDto) {
        boolean result = blogTalkService.updateTalk(id, blogTalkDto);
        return result ? Result.sccuess("更新成功") : Result.error("更新失败");
    }
    
    /**
     * 获取说说详情
     * @param id 说说ID
     * @return 说说详情
     */
    @GetMapping("/{id}")
    public Result getTalkDetail(@PathVariable @NotNull(message = "说说ID不能为空") Integer id) {
        BlogTalkVo blogTalkVo = blogTalkService.getTalkDetail(id);
        return blogTalkVo != null ? Result.sccuess(blogTalkVo) : Result.error("获取失败");
    }
}