package com.example.modules.auth.mapper;

import com.example.entity.system.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SysUserMapper {

    @Select("select * from sys_user where user_id = #{userId} and deleted = 0")
    SysUser selectById(Long userId);

    @Select("select * from sys_user where username = #{username} and deleted = 0")
    SysUser selectByUsername(String username);

    @Select("select * from sys_user where phone = #{phone} and deleted = 0")
    SysUser selectByPhone(String phone);

    @Select("select token_version from sys_user where user_id = #{userId} and deleted = 0")
    Integer selectTokenVersion(Long userId);

    @org.apache.ibatis.annotations.Update("update sys_user set token_version = token_version + 1 where user_id = #{userId} and deleted = 0")
    int incrementTokenVersion(Long userId);
}
