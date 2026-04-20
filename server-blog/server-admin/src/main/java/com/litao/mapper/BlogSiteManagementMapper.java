package com.litao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.litao.entity.BlogConfig;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BlogSiteManagementMapper extends BaseMapper<BlogConfig> {
}
