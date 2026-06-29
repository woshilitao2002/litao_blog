package com.litao.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.litao.Result;
import com.litao.entity.BlogArticleTag;
import com.litao.entity.BlogTag;
import com.litao.service.ArticleTagService;
import com.litao.service.BlogArticleTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController

public class TagWebController extends BaseWebController  {

    @Autowired
    private ArticleTagService articleTagService;

    @Autowired
    private BlogArticleTagService blogArticleTagService;

    @GetMapping("/tags")
    public Result getTagList() {
        QueryWrapper<BlogTag> tagWrapper = new QueryWrapper<>();
        tagWrapper.orderByDesc("id");
        List<BlogTag> tags = articleTagService.list(tagWrapper);
        List<Map<String, Object>> result = new ArrayList<>();

        for (BlogTag tag : tags) {
            QueryWrapper<BlogArticleTag> countWrapper = new QueryWrapper<>();
            countWrapper.eq("tag_id", tag.getId());
            long articleCount = blogArticleTagService.count(countWrapper);

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", tag.getId());
            item.put("tagName", tag.getTagName());
            item.put("articleCount", articleCount);
            result.add(item);
        }

        return Result.sccuess(result);
    }
}
