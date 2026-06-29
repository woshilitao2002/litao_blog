package com.litao.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.Result;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.dto.BlogTagDto;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.entity.BlogCategory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.entity.BlogTag;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.service.ArticleTagService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.vo.TagDictionary;
import lombok.extern.slf4j.Slf4j;
import cn.dev33.satoken.annotation.SaCheckRole;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RestController
@SaCheckRole("admin")
@RequestMapping("/article/tag")
@Slf4j
public class ArticleTagController {
    @Autowired
    private ArticleTagService articleTagService;

    //获取标签字典
    @GetMapping("/getTagDictionary")
    public Result getTagDictionary(){
        List<BlogTag> list = articleTagService.list();

            List<TagDictionary> tagList = new ArrayList<>();

       list.forEach(item->{
           TagDictionary tagDictionary = new TagDictionary();
           tagDictionary.setTagName(item.getTagName());
           tagDictionary.setId(item.getId());
           tagList.add(tagDictionary);
       });
       return Result.sccuess(tagList);
    }
    //分页查询标签列表
    @GetMapping("/list")
    public Result  getList(BlogTagDto tagDto){
        log.info("标签管理数据:{}", tagDto);
        //实例化分页工具
        IPage<BlogTag> page = new Page<>(tagDto.getPageNum(),tagDto.getPageSize());
        //实例化条件构造器
        QueryWrapper<BlogTag> queryWrapper = new QueryWrapper<>();
        if(ObjectUtils.isNotNull(tagDto.getTagName()))
        {
            queryWrapper.like("tag_name",tagDto.getTagName());
        }
        IPage<BlogTag> page1 = articleTagService.page(page, queryWrapper);
        log.info("查询标签列表:{}", page1.getRecords());
        return Result.sccuess(page1);
    }
    //新增标签
    @PostMapping("/add")
    public Result addTag(@RequestBody BlogTag blogTag) {
        //查询标签是否存在
        QueryWrapper<BlogTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("tag_name",blogTag.getTagName());
        BlogTag one = articleTagService.getOne(queryWrapper);

        if(one!=null)
        {
            return Result.error("标签已存在");
        }
        blogTag.setCreateTime(new Date());
        boolean save = articleTagService.save(blogTag);
        if(save)

        {
            return Result.sccuess("新增成功");
        }
        return Result.error("新增失败");
    }

    //删除
    @DeleteMapping("/delete/{id}")
    public Result deleteTag(@PathVariable List<Integer> id)
    {
        log.info("删除:{}", id.toString());
        boolean b = articleTagService.removeByIds(id);
        if (b)
        {
            return Result.sccuess("删除成功");
        }
        return Result.error("删除失败");
    }


    //根据id查询
    @GetMapping("/get/tagById")
    public Result getCategoryById(@RequestParam(value = "id") Integer id)
    {
        BlogTag byId = articleTagService.getById(id);
        if(byId!=null)
        {
            return Result.sccuess(byId);
        }
        return Result.error("获取失败");
    }
    //根据id修改标签
    @PutMapping("/put/tagById")
    public Result putCategoryById(@RequestBody BlogTag blogTag)
    {
        // 验证ID是否存在
        if (blogTag.getId() == null) {
            return Result.error("标签ID不能为空");
        }

        BlogTag existingCategory = articleTagService.getById(blogTag.getId());
        if (existingCategory == null) {
            return Result.error("标签不存在");
        }

        // 检查标签名称是否已存在（排除当前标签）
        QueryWrapper<BlogTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("tag_name", blogTag.getTagName())
                .ne("id", blogTag.getId());

        if (articleTagService.count(queryWrapper) > 0) {
            return Result.error("标签名称已存在");
        }

        // 执行更新
        boolean isSuccess = articleTagService.updateById(blogTag);

        return isSuccess ? Result.sccuess("修改成功") : Result.error("修改失败");
    }
}
