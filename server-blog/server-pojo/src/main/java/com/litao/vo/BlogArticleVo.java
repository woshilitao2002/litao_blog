package com.litao.vo;

import com.litao.entity.BlogArticle;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BlogArticleVo  {
  private BlogArticle blogArticle;
  private String categoryName;
  private List<String> tagNameList;
  /** 点赞数 */
  private Integer likeCount;

}
