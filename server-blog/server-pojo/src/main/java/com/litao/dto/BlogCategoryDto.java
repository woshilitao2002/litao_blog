package com.litao.dto;


import com.litao.Page;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class BlogCategoryDto extends Page {
    private String categoryName;


}
