package com.litao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("<script>SELECT u.*, r.id as role_id, r.role_code, r.role_name FROM `user` u "
            + "LEFT JOIN sys_user_role ur ON u.id = ur.user_id "
            + "LEFT JOIN sys_role r ON r.id = ur.role_id "
            + "<where>"
            + "<if test='username != null and username != \"\"'>AND u.username LIKE CONCAT('%', #{username}, '%')</if>"
            + "<if test='roleCode != null and roleCode != \"\"'>AND r.role_code = #{roleCode}</if>"
            + "</where>"
            + "ORDER BY u.id DESC</script>")
    IPage<User> selectUserPage(Page<User> page, @Param("username") String username, @Param("roleCode") String roleCode);
}
