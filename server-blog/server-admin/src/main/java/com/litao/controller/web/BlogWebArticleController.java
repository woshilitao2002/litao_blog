package com.litao.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.Result;
import com.litao.controller.ArticleController;
import com.litao.entity.BlogArticle;
import com.litao.service.ArticleService;
import com.litao.utils.IpUtils;
import com.litao.vo.BlogArchivesListVo;
import com.litao.vo.BlogArchivesVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@Slf4j
public class BlogWebArticleController extends BaseWebController {
    @Autowired
    private ArticleController articleController;
    @Autowired
    private ArticleService articleService;
    
    @RequestMapping("/articles/detail/{id}")
    public Result getArticleDetail(@PathVariable("id") Integer id) {
        Result result = articleController.getArticleDetail(id);
        if ((Integer)result.get("code") == 200) {
            Map<String, Object> articleMap = (Map<String, Object>) result.get("data");
            
            Integer authorId = (Integer) articleMap.get("authorId");
            Integer currentId = (Integer) articleMap.get("id");
            
            // 获取作者的其他文章（前5篇，排除当前文章）
            QueryWrapper<BlogArticle> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("author_id", authorId)
                       .ne("id", currentId)
                       .eq("status", 1)
                       .orderByDesc("create_time")
                       .last("LIMIT 5");
            List<BlogArticle> authorArticles = articleService.list(queryWrapper);
            
            // 获取上一篇和下一篇
            // 上一篇：创建时间小于当前文章的最近一篇
            QueryWrapper<BlogArticle> prevQuery = new QueryWrapper<>();
            prevQuery.lt("id", currentId)
                    .eq("status", 1)
                    .orderByDesc("id")
                    .last("LIMIT 1");
            BlogArticle prevArticle = articleService.getOne(prevQuery);
            
            // 下一篇：创建时间大于当前文章的最近一篇
            QueryWrapper<BlogArticle> nextQuery = new QueryWrapper<>();
            nextQuery.gt("id", currentId)
                    .eq("status", 1)
                    .orderByAsc("id")
                    .last("LIMIT 1");
            BlogArticle nextArticle = articleService.getOne(nextQuery);
            
            // 构建返回结果
            Map<String, Object> response = new HashMap<>();
            response.put("article", articleMap);
            response.put("authorArticles", authorArticles);
            response.put("prevArticle", prevArticle);
            response.put("nextArticle", nextArticle);
            
            return Result.sccuess("查询成功", response);
        }
        return result;
    }
    /**
     * 获取文章时间轴
     * */
    @GetMapping("/articles/archives")
    public Result getArticleTimeLine(
        @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
        @RequestParam(name = "pageSize", defaultValue = "5") Integer pageSize
    ) {
        //创建分页查询
        Page<BlogArticle> page = new Page<>(pageNum,pageSize);
        // 创建查询条件
        QueryWrapper<BlogArticle> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                   .orderByDesc("create_time");
        Page<BlogArticle> page1 = articleService.page(page, queryWrapper);
        SimpleDateFormat date = new SimpleDateFormat("yyyy");
        BlogArchivesVo blogArchivesVo = new BlogArchivesVo();
        // 按年份分组
        Map<String, BlogArchivesListVo> yearMap = new HashMap<>();
        page1.getRecords().forEach(item->{
            String year = date.format(item.getCreateTime());
            BlogArchivesListVo blogArchivesListVo = yearMap.get(year);
            if (blogArchivesListVo == null) {
                blogArchivesListVo = new BlogArchivesListVo();
                blogArchivesListVo.setYear(year);
                blogArchivesListVo.setArticleList(new ArrayList<>());
                yearMap.put(year, blogArchivesListVo);
            }
            blogArchivesListVo.getArticleList().add(item);
        });
        blogArchivesVo.setList(new ArrayList<>(yearMap.values()));
        blogArchivesVo.setTotal(page1.getTotal());
        
        return Result.sccuess("查询成功",blogArchivesVo);
    }
    /**
     * 根据分类获取文章列表
     * */
    @GetMapping("/articles/category/{categoryId}")
    public Result getArticleListByCategoryId(
        @PathVariable("categoryId") Integer categoryId,
        @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
        @RequestParam(name = "pageSize", defaultValue = "5") Integer pageSize
    ) {
        //创建分页查询
        Page<BlogArticle> page = new Page<>(pageNum,pageSize);
        // 创建查询条件
        QueryWrapper<BlogArticle> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1).eq("category_id", categoryId).orderByAsc("is_top").orderByAsc("article_order");
        Page<BlogArticle> page1 = articleService.page(page, queryWrapper);


        return Result.sccuess("查询成功").put("list", page1.getRecords()).put("total", page1.getTotal());
    }
    /**
     * 根据标签获取文章列表
     *
     * */
    
    //增加文章的访问次数
//    @PutMapping("/addViewCount/{id}")
//    public Result addViewCount(@PathVariable("id") Integer id, HttpServletRequest request)
//    {
//        String clientIP = IpUtils.getClientIP(request);
//    }
}
