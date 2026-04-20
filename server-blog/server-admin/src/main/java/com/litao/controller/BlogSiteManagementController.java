package com.litao.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.litao.Result;
import com.litao.entity.BlogConfig;
import com.litao.service.BlogSiteManagementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;
/**
 * 网站信息管理
 * */
@RestController
@RequestMapping("/blogSiteManagement")
@Slf4j
public class BlogSiteManagementController {
    @Autowired
    private BlogSiteManagementService blogSiteManagementService;
    //获取博客信息
    @GetMapping("/info")
    public Result getBlogSiteInfo() {
        QueryWrapper<BlogConfig>  wrapper=new QueryWrapper<>();
        BlogConfig blogConfig =blogSiteManagementService.getOne(wrapper);
        if(blogConfig!=null){
            return Result.sccuess("查询成功",blogConfig);
        }
        return Result.error("查询失败");
    }
    //修改博客信息
    @PutMapping("/update")
    public Result updateBlogSiteInfo(@RequestBody BlogConfig blogConfig) {
        log.info("修改博客信息:{}",blogConfig);
        boolean update = blogSiteManagementService.updateById(blogConfig);
        if(update){
            return Result.sccuess("修改成功");
        }
        return Result.error("修改失败");
    }
}
