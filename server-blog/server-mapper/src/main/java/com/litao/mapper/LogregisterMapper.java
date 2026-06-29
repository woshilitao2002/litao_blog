package com.litao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.litao.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LogregisterMapper extends BaseMapper<User> {

//        @Select("select * from user where username=#{username} ")
//        List<User> selectByUsername(String username);
}
