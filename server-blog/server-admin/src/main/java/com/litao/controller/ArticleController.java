package com.litao.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.Result;


import com.litao.annotation.Idempotent;
import com.litao.dto.BlogArticleDto;
import com.litao.entity.BlogArticle;
import com.litao.entity.BlogArticleTag;
import com.litao.entity.BlogCategory;
import com.litao.entity.BlogTag;
import com.litao.service.ArticleCategoryService;
import com.litao.service.ArticleService;
import com.litao.service.ArticleTagService;
import com.litao.service.LikeThumbsService;
import com.litao.service.BlogArticleTagService;
import com.litao.service.UserInfoService;
import com.litao.entity.User;
import com.litao.utils.MinioUtil;
import com.litao.vo.BlogArticleVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/articles")
@Slf4j
public class ArticleController {
    @Autowired
    private MinioUtil minioUtil;
    @Autowired
    private ArticleService articleService;
    @Autowired
    private ArticleCategoryService articleCategoryService;
    @Autowired
    private ArticleTagService articleTagService;
    @Autowired
    private BlogArticleTagService blogArticleTagService;
    @Autowired
    private UserInfoService userInfoService;
    @Autowired
    private LikeThumbsService likeThumbsService;
    /**
     * 获取前台文章列表
     * */
    @GetMapping("/blogWeb/list")
    public Result getAriticleList(@RequestParam(name = "pageNum",defaultValue = "1") Integer pageNum,
                                  @RequestParam(name = "pageSize",defaultValue = "5") Integer pageSize){
        //创建分页查询
        Page<BlogArticle> page = new Page<>(pageNum,pageSize);
        // 创建查询条件
        QueryWrapper<BlogArticle> queryWrapper = new QueryWrapper<>();
        //获取状态为1的文章,并排序
        queryWrapper.eq("status", 1).orderByAsc("is_top").orderByAsc("article_order");

        Page<BlogArticle> page1 = articleService.page(page, queryWrapper);

        // 处理每篇文章的数据，添加分类和标签信息
        List<BlogArticleVo> articleVoList = page1.getRecords().stream().map(article -> {
            BlogArticleVo blogArticleVo = new BlogArticleVo();
            blogArticleVo.setBlogArticle(article);

            // 添加分类信息
            if (article.getCategoryId() != null) {
                BlogCategory category = articleCategoryService.getById(article.getCategoryId());
                if (category != null) {
                    blogArticleVo.setCategoryName(category.getCategoryName());
                }
            }

            // 添加标签信息
            QueryWrapper<BlogArticleTag> tagQueryWrapper = new QueryWrapper<>();
            tagQueryWrapper.eq("article_id", article.getId());
            List<BlogArticleTag> articleTags = blogArticleTagService.list(tagQueryWrapper);

            if (articleTags != null && !articleTags.isEmpty()) {
                List<Integer> tagIds = articleTags.stream()
                        .map(BlogArticleTag::getTagId)
                        .collect(Collectors.toList());

                QueryWrapper<BlogTag> tagQuery = new QueryWrapper<>();
                tagQuery.in("id", tagIds);
                List<BlogTag> tags = articleTagService.list(tagQuery);

                if (tags != null && !tags.isEmpty()) {
                    List<String> tagNames = tags.stream()
                            .map(BlogTag::getTagName)
                            .collect(Collectors.toList());
                    blogArticleVo.setTagNameList(tagNames);
                }
            }

            // 添加点赞数（type=1 表示文章）
            blogArticleVo.setLikeCount(likeThumbsService.getLikeCount(1, article.getId()));

            return blogArticleVo;
        }).collect(Collectors.toList());

        // 构建返回结果
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("total", page1.getTotal());
        result.put("records", articleVoList);

        return Result.sccuess("获取前台文章列表", result);
    }


    //上传文章背景图
    @PostMapping("/upload")
    public Result upload(MultipartFile file){
      log.info("上传的文件:{}",file);
      if(file==null)
      {
          return Result.error("上传文件不能为空");
      }
      Map<String, String> stringStringMap = minioUtil.uploadFile(file);
      if(stringStringMap!=null)
      {
          return Result.sccuess("上传成功",stringStringMap);
      }
        return Result.error("上传失败");
    }
    //新增文章
    @PostMapping("/add")
    @Idempotent(timeout = 1)
    @Transactional(rollbackFor = Exception.class)
    public Result addArticle(@RequestBody BlogArticleDto blogArticleDto) {
        log.info("新增文章:{}", blogArticleDto);

        if (blogArticleDto == null) {
            return Result.error("新增文章不能为空");
        }

        BlogCategory category = blogArticleDto.getCategory();
        if (category == null || category.getId() == null) {
            return Result.error("分类不能为空");
        }

        // 检查分类是否存在
        BlogCategory byId = articleCategoryService.getById(category.getId());
        if (byId == null) {
            QueryWrapper<BlogCategory> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("category_name", category.getCategoryName());
            BlogCategory one = articleCategoryService.getOne(queryWrapper);
            if (one != null) {
                return Result.error("分类已存在");
            }
            category.setCreateTime(new Date());
            articleCategoryService.save(category);
        }

        List<BlogTag> tagLists = blogArticleDto.getTagLists();
        if (tagLists != null) {
            for (BlogTag item : tagLists) {
                QueryWrapper<BlogTag> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("tag_name", item.getTagName());
                BlogTag existingTag = articleTagService.getOne(queryWrapper);
                if (existingTag == null) {
                    item.setCreateTime(new Date());
                    articleTagService.save(item);
                    // 保存后，将新生成的ID设置回原对象
                    item.setId(item.getId()); // MyBatis-Plus 会自动回填ID
                } else {
                    // 如果标签已存在，使用已存在的标签ID
                    item.setId(existingTag.getId());
                }
            }
        }

        // 新增文章
        BlogArticle blogArticle = new BlogArticle();
        blogArticle.setArticleTitle(blogArticleDto.getArticleTitle());
        blogArticle.setAuthorId(blogArticleDto.getAuthorId()); // 修复：使用dto的authorId
        blogArticle.setCategoryId(category.getId());
        blogArticle.setArticleContent(blogArticleDto.getArticleContent());
        blogArticle.setArticleCover(blogArticleDto.getArticleCover());
        blogArticle.setIsTop(blogArticleDto.getIsTop());
        blogArticle.setStatus(blogArticleDto.getStatus());
        blogArticle.setType(blogArticleDto.getType());
        blogArticle.setOriginUrl(blogArticleDto.getOriginUrl());
        blogArticle.setCreateTime(new Date());
        blogArticle.setArticleDescription(blogArticleDto.getArticleDescription());
        blogArticle.setArticleOrder(blogArticleDto.getArticleOrder());

        // 保存文章
        boolean save = articleService.save(blogArticle);
        if (save && tagLists != null) {
            for (BlogTag item : tagLists) {
                BlogArticleTag blogArticleTag = new BlogArticleTag();
                blogArticleTag.setArticleId(blogArticle.getId());
                blogArticleTag.setTagId(item.getId());
                blogArticleTag.setCreateTime(new Date());
                blogArticleTagService.save(blogArticleTag);
            }
        }

        return Result.sccuess("新增成功");
    }

    //获取文章列表
    @GetMapping("/list")
    public Result getArticleList(@RequestParam(required = false) String articleTitle,
                               @RequestParam(required = false) Integer categoryId,

                               @RequestParam(required = false) Integer status,
                               @RequestParam(required = false) Integer isTop,
                               @RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("获取文章列表参数: articleTitle={}, categoryId={}, status={}, pageNum={}, pageSize={}",
                articleTitle, categoryId,  status,isTop, pageNum, pageSize);

        // 创建分页对象
        Page<BlogArticle> page = new Page<>(pageNum, pageSize);
//
//        // 创建查询条件
        QueryWrapper<BlogArticle> queryWrapper = new QueryWrapper<>();
//
        // 添加条件
        if (articleTitle != null && !articleTitle.trim().isEmpty()) {
            queryWrapper.like("article_title", articleTitle);
        }
        if (categoryId != null && categoryId != 0) {
            queryWrapper.eq("category_id", categoryId);
        }
        if (status != null && status != 0) {
            queryWrapper.eq("status", status);

        }
        if(isTop != null && isTop != 0)
        {
            queryWrapper.eq("is_top", isTop);
        }
//
//        // 按创建时间倒序排列
        queryWrapper.orderByDesc("create_time");
//
//        // 执行分页查询
        IPage<BlogArticle> articlePage = articleService.page(page, queryWrapper);

        // 处理每篇文章的数据，添加分类、标签和作者信息
        List<Map<String, Object>> records = articlePage.getRecords().stream().map(article -> {
            Map<String, Object> articleMap = convertToMap(article);

            // 添加分类信息
            if (article.getCategoryId() != null) {
                BlogCategory category = articleCategoryService.getById(article.getCategoryId());
                articleMap.put("category", category);
            }

            // 添加作者信息
            if (article.getAuthorId() != null) {
                User author = userInfoService.getById(article.getAuthorId());
                author.setPassword(null);
                articleMap.put("author", author);
            }

            // 添加标签信息
            QueryWrapper<BlogArticleTag> tagQueryWrapper = new QueryWrapper<>();
            tagQueryWrapper.eq("article_id", article.getId());
            List<BlogArticleTag> articleTags = blogArticleTagService.list(tagQueryWrapper);

            if (articleTags != null && !articleTags.isEmpty()) {
                List<Integer> tagIds = articleTags.stream()
                        .map(BlogArticleTag::getTagId)
                        .collect(Collectors.toList());

                QueryWrapper<BlogTag> tagQuery = new QueryWrapper<>();
                tagQuery.in("id", tagIds);
                List<BlogTag> tags = articleTagService.list(tagQuery);
                articleMap.put("tagLists", tags);
            }

            return articleMap;
        }).collect(Collectors.toList());

        // 构建返回结果
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("total", articlePage.getTotal());
        result.put("records", records);

        return Result.sccuess("查询成功", result);
    }

    //删除文章
    @DeleteMapping("/delete/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result deleteArticle(@PathVariable Integer id) {
        log.info("删除文章: id={}", id);

        if (id == null) {
            return Result.error("文章ID不能为空");
        }

        // 检查文章是否存在
        BlogArticle article = articleService.getById(id);
        if (article == null) {
            return Result.error("文章不存在");
        }

        // 删除文章与标签的关联关系
        QueryWrapper<BlogArticleTag> tagQueryWrapper = new QueryWrapper<>();
        tagQueryWrapper.eq("article_id", id);
        blogArticleTagService.remove(tagQueryWrapper);

        // 删除文章
        boolean result = articleService.removeById(id);

        if (result) {
            return Result.sccuess("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    //更新文章置顶状态
    @PutMapping("/update/top")
    public Result updateArticleTop(@RequestBody Map<String, Object> params) {
        log.info("更新文章置顶状态: {}", params);

        // 处理可能为字符串类型的参数
        Integer id = null;
        Integer isTop = null;

        try {
            if (params.get("id") != null) {
                if (params.get("id") instanceof String) {
                    id = Integer.parseInt((String) params.get("id"));
                } else {
                    id = (Integer) params.get("id");
                }
            }

            if (params.get("isTop") != null) {
                if (params.get("isTop") instanceof String) {
                    isTop = Integer.parseInt((String) params.get("isTop"));
                } else {
                    isTop = (Integer) params.get("isTop");
                }
            }
        } catch (NumberFormatException e) {
            log.error("参数类型转换失败: ", e);
            return Result.error("参数格式错误");
        }

        if (id == null || isTop == null) {
            return Result.error("参数不完整");
        }

        // 检查文章是否存在
        BlogArticle article = articleService.getById(id);
        if (article == null) {
            return Result.error("文章不存在");
        }

        // 更新置顶状态
        article.setIsTop(isTop);
        article.setUpdateTime(new Date());
        boolean result = articleService.updateById(article);

        if (result) {
            return Result.sccuess("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }

    //获取文章详情
    @GetMapping("/detail/{id}")
    public Result getArticleDetail(@PathVariable Integer id) {
        log.info("获取文章详情: id={}", id);

        if (id == null) {
            return Result.error("文章ID不能为空");
        }

        // 检查文章是否存在
        BlogArticle article = articleService.getById(id);
        if (article == null) {
            return Result.error("文章不存在");
        }

        // 转换为Map并添加关联信息
        Map<String, Object> articleMap = convertToMap(article);

        // 添加分类信息
        if (article.getCategoryId() != null) {
            BlogCategory category = articleCategoryService.getById(article.getCategoryId());
            articleMap.put("category", category);
        }

        // 添加作者信息
        if (article.getAuthorId() != null) {
            User author = userInfoService.getById(article.getAuthorId());
            author.setPassword(null);
            articleMap.put("author", author);
        }

        // 添加标签信息
        QueryWrapper<BlogArticleTag> tagQueryWrapper = new QueryWrapper<>();
        tagQueryWrapper.eq("article_id", article.getId());
        List<BlogArticleTag> articleTags = blogArticleTagService.list(tagQueryWrapper);

        if (articleTags != null && !articleTags.isEmpty()) {
            List<Integer> tagIds = articleTags.stream()
                    .map(BlogArticleTag::getTagId)
                    .collect(Collectors.toList());

            QueryWrapper<BlogTag> tagQuery = new QueryWrapper<>();
            tagQuery.in("id", tagIds);
            List<BlogTag> tags = articleTagService.list(tagQuery);
            articleMap.put("tagLists", tags);
        }

        return Result.sccuess("查询成功", articleMap);
    }




    //获取用户端文章详情
    @GetMapping("/blogWeb/detail/{id}")
    public Result getArticleBlogWeb(@PathVariable Integer id)
    {
        log.info("获取用户端文章详情:{}",id);
        return Result.sccuess("获取成功");
    }
    //更新文章
    @PutMapping("/update")
    @Idempotent(timeout = 1)
    @Transactional(rollbackFor = Exception.class)
    public Result updateArticle(@RequestBody BlogArticleDto blogArticleDto) {
        log.info("更新文章: {}", blogArticleDto);

        if (blogArticleDto == null || blogArticleDto.getId() == null) {
            return Result.error("文章ID不能为空");
        }

        // 检查文章是否存在
        BlogArticle existingArticle = articleService.getById(blogArticleDto.getId());
        if (existingArticle == null) {
            return Result.error("文章不存在");
        }

        BlogCategory category = blogArticleDto.getCategory();
        if (category == null || category.getId() == null) {
            return Result.error("分类不能为空");
        }

        // 检查分类是否存在
        BlogCategory byId = articleCategoryService.getById(category.getId());
        if (byId == null) {
            QueryWrapper<BlogCategory> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("category_name", category.getCategoryName());
            BlogCategory one = articleCategoryService.getOne(queryWrapper);
            if (one != null) {
                return Result.error("分类已存在");
            }
            category.setCreateTime(new Date());
            articleCategoryService.save(category);
        }

        List<BlogTag> tagLists = blogArticleDto.getTagLists();
        if (tagLists != null) {
            for (BlogTag item : tagLists) {
                QueryWrapper<BlogTag> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("tag_name", item.getTagName());
                BlogTag existingTag = articleTagService.getOne(queryWrapper);
                if (existingTag == null) {
                    item.setCreateTime(new Date());
                    articleTagService.save(item);
                    // 保存后，将新生成的ID设置回原对象
                    item.setId(item.getId()); // MyBatis-Plus 会自动回填ID
                } else {
                    // 如果标签已存在，使用已存在的标签ID
                    item.setId(existingTag.getId());
                }
            }
        }

        // 更新文章
        existingArticle.setArticleTitle(blogArticleDto.getArticleTitle());
        existingArticle.setCategoryId(category.getId());
        existingArticle.setArticleContent(blogArticleDto.getArticleContent());
        existingArticle.setArticleCover(blogArticleDto.getArticleCover());
        existingArticle.setIsTop(blogArticleDto.getIsTop());
        existingArticle.setStatus(blogArticleDto.getStatus());
        existingArticle.setType(blogArticleDto.getType());
        existingArticle.setOriginUrl(blogArticleDto.getOriginUrl());
        existingArticle.setUpdateTime(new Date());
        existingArticle.setArticleDescription(blogArticleDto.getArticleDescription());
        existingArticle.setArticleOrder(blogArticleDto.getArticleOrder());

        // 保存文章
        boolean update = articleService.updateById(existingArticle);

        if (update) {
            // 删除原有的文章标签关联
            QueryWrapper<BlogArticleTag> deleteTagWrapper = new QueryWrapper<>();
            deleteTagWrapper.eq("article_id", existingArticle.getId());
            blogArticleTagService.remove(deleteTagWrapper);

            // 添加新的文章标签关联
            if (tagLists != null) {
                for (BlogTag item : tagLists) {
                    BlogArticleTag blogArticleTag = new BlogArticleTag();
                    blogArticleTag.setArticleId(existingArticle.getId());
                    blogArticleTag.setTagId(item.getId());
                    blogArticleTag.setCreateTime(new Date());
                    blogArticleTagService.save(blogArticleTag);
                }
            }
        }

        return Result.sccuess("更新成功");
    }

    // 辅助方法：将BlogArticle对象转换为Map
    private Map<String, Object> convertToMap(BlogArticle article) {
        Map<String, Object> map = new java.util.HashMap<>();
        map.put("id", article.getId());
        map.put("articleTitle", article.getArticleTitle());
        map.put("authorId", article.getAuthorId());
        map.put("categoryId", article.getCategoryId());
        map.put("articleContent", article.getArticleContent());
        map.put("articleCover", article.getArticleCover());
        map.put("isTop", article.getIsTop());
        map.put("status", article.getStatus());
        map.put("type", article.getType());
        map.put("originUrl", article.getOriginUrl());
        map.put("createTime", article.getCreateTime());
        map.put("updateTime", article.getUpdateTime());
        map.put("viewTimes", article.getViewTimes());
        map.put("articleDescription", article.getArticleDescription());
        map.put("thumbsUpTimes", article.getThumbsUpTimes());
        map.put("readingDuration", article.getReadingDuration());
        map.put("order", article.getArticleOrder());
        return map;
    }
}
