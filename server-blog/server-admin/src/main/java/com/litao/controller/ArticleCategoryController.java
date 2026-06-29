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
import com.litao.dto.BlogCategoryDto;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.entity.BlogCategory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.entity.BlogTag;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.entity.User;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.service.ArticleCategoryService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.vo.CategoryDictionary;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.litao.vo.TagDictionary;
import lombok.extern.slf4j.Slf4j;
import cn.dev33.satoken.annotation.SaCheckRole;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

//分类管理
@RestController
@SaCheckRole("admin")
@RequestMapping("/article")
@Slf4j
public class ArticleCategoryController {
    @Autowired
    private ArticleCategoryService articleCategoryService;



    //获取分类字典
    @GetMapping("/getCategoryDictionary")
    public Result getTagDictionary(){
        List<BlogCategory> list = articleCategoryService.list();
        List<CategoryDictionary> categoryList = new ArrayList<>();
        list.forEach(item->{
            CategoryDictionary categoryDictionary = new CategoryDictionary();
            categoryDictionary.setCategoryName(item.getCategoryName());
            categoryDictionary.setId(item.getId());
            categoryList.add(categoryDictionary);
        });
        return Result.sccuess(categoryList);
    }

            //获取分类列表
    @GetMapping("/list")
    public Result getCategoryList(BlogCategoryDto blogCategoryDto) {
            log.info("分类管理数据:{}", blogCategoryDto);
//        //实例化分页工具
        IPage<BlogCategory> page = new Page<>(blogCategoryDto.getPageNum(),blogCategoryDto.getPageSize());
        //实例化条件构造器
        QueryWrapper<BlogCategory> queryWrapper = new QueryWrapper<>();
        if(ObjectUtils.isNotNull(blogCategoryDto.getCategoryName()))
        {
            queryWrapper.like("category_name",blogCategoryDto.getCategoryName());
        }
        IPage<BlogCategory> page1 = articleCategoryService.page(page, queryWrapper);
        log.info("查询分类列表:{}", page1.getRecords());
        return Result.sccuess(page1);
    }
    //新增分类
    @PostMapping("/add/category")
    public Result addCategory(@RequestBody BlogCategory blogCategory) {
        //查询分类是否存在
        QueryWrapper<BlogCategory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("category_name",blogCategory.getCategoryName());
        BlogCategory one = articleCategoryService.getOne(queryWrapper);

        if(one!=null)
        {
            return Result.error("分类已存在");
        }
        blogCategory.setCreateTime(new Date());
        boolean save = articleCategoryService.save(blogCategory);
        if(save)

        {
            return Result.sccuess("新增成功");
        }
        return Result.error("新增失败");
    }
    //删除
    @DeleteMapping("/delete/category/{id}")
    public Result deleteCategory(@PathVariable List<Integer> id)
    {
        log.info("删除:{}", id.toString());
        boolean b = articleCategoryService.removeByIds(id);
        if (b)
        {
            return Result.sccuess("删除成功");
        }
        return Result.error("删除失败");
    }
    //根据id查询
    @GetMapping("/get/categoryById")
    public Result getCategoryById(@RequestParam(value = "id") Integer id)
    {
        BlogCategory byId = articleCategoryService.getById(id);
        if(byId!=null)
        {
            return Result.sccuess(byId);
        }
        return Result.error("获取失败");
    }
    //根据id修改分类
    @PutMapping("/put/categoryById")
    public Result putCategoryById(@RequestBody BlogCategory category)
    {
        // 验证ID是否存在
        if (category.getId() == null) {
            return Result.error("分类ID不能为空");
        }

        BlogCategory existingCategory = articleCategoryService.getById(category.getId());
        if (existingCategory == null) {
            return Result.error("分类不存在");
        }

        // 检查分类名称是否已存在（排除当前分类）
        QueryWrapper<BlogCategory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("category_name", category.getCategoryName())
                .ne("id", category.getId());

        if (articleCategoryService.count(queryWrapper) > 0) {
            return Result.error("分类名称已存在");
        }

        // 执行更新
        boolean isSuccess = articleCategoryService.updateById(category);

        return isSuccess ? Result.sccuess("修改成功") : Result.error("修改失败");
    }


}
