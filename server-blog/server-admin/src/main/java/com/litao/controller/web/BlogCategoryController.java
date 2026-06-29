package com.litao.controller.web;

import com.litao.Result;
import com.litao.controller.ArticleCategoryController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BlogCategoryController extends BaseWebController {
    @Autowired
    private ArticleCategoryController articleCategoryController;
    @GetMapping("/categories")
    public Result getCategories() {


        return articleCategoryController.getTagDictionary();
    }
}
