package com.studentmgmt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.studentmgmt.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    @Select("SELECT * FROM sys_user WHERE username = #{username} AND enabled = 1")
    User findByUsername(String username);
    
    @Select("SELECT COUNT(*) FROM sys_user WHERE role = #{role}")
    int countByRole(String role);
}
