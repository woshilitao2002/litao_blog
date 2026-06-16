package com.litao.mapper;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BlogInfoMapper {
    Long selectViewCount();
    int updateViewCount(long increment);
}
