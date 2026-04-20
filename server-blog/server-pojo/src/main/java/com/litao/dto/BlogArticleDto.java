package com.litao.dto;
import com.litao.entity.BlogCategory;
import com.litao.entity.BlogTag;
import lombok.Data;
import lombok.ToString;

import java.util.List;

@Data
@ToString
public class BlogArticleDto {

    private Integer id;  // 文章ID，用于更新文章
    private String articleContent;
    private String articleCover;
    private String articleDescription;
    private String articleTitle;
    private Integer authorId;
    private BlogCategory category;
    private Integer isTop;
    private Integer articleOrder;
    private String originUrl;
    private Integer status;
    private List<BlogTag> tagLists;
    private Integer type;




}
