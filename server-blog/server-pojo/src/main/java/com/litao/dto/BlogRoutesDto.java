package com.litao.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

@Data
public class BlogRoutesDto {

    private String path;

    private String pathName;

    private String bgImage;
}
