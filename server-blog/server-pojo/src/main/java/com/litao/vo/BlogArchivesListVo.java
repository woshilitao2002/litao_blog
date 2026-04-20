package com.litao.vo;

import com.litao.entity.BlogArticle;
import lombok.Data;

import java.util.List;

@Data
public class BlogArchivesListVo {
    private String year;
    private List<BlogArticle> articleList;
}
