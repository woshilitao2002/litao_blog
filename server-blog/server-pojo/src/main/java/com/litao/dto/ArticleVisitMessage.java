package com.litao.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ArticleVisitMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer articleId;
    private String userIp;
    private Long timestamp;
    private String userAgent;
}