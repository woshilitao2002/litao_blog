package com.litao.vo;

import com.litao.entity.BlogArticle;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class BlogArchivesVo {
    private List<BlogArchivesListVo> list;
    private Long total;

}
