package com.litao;

import lombok.Data;
import java.util.List;

@Data
public class Page<T> {
    private Long pageNum;
    private Long pageSize;
    private List<T> records;
    private Long total;
    private Long current;
    private Long size;
}
