package com.example.modules.auth.mapper;

import com.example.entity.system.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface SysUserMapper {

    @Select("select * from sys_user where user_id = #{userId} and deleted = 0")
    SysUser selectById(Long userId);

    @Select("select * from sys_user where username = #{username} and deleted = 0")
    SysUser selectByUsername(String username);

    @Select("select * from sys_user where phone = #{phone} and deleted = 0")
    SysUser selectByPhone(String phone);

    @org.apache.ibatis.annotations.Update("update sys_user set openid = #{openid}, nickname = COALESCE(#{nickname}, nickname), updated_at = CURRENT_TIMESTAMP where user_id = #{userId} and deleted = 0 and (openid is null or openid = #{openid})")
    int bindOpenid(@org.apache.ibatis.annotations.Param("userId") Long userId,
                   @org.apache.ibatis.annotations.Param("openid") String openid,
                   @org.apache.ibatis.annotations.Param("nickname") String nickname);

    @Select("select token_version from sys_user where user_id = #{userId} and deleted = 0")
    Integer selectTokenVersion(Long userId);

    @Select("select * from sys_user where openid = #{openid} and deleted = 0")
    SysUser selectByOpenid(String openid);

    @Insert("insert into sys_user (username, password, nickname, phone, openid, status) values (#{username}, #{password}, #{nickname}, #{phone}, #{openid}, 1)")
    @Options(useGeneratedKeys = true, keyProperty = "userId", keyColumn = "user_id")
    int insert(SysUser user);

    @Select("select role_id from sys_role where role_code = #{roleCode} and status = 1 and deleted = 0")
    Long selectRoleId(String roleCode);

    @Insert("insert into sys_user_role (user_id, role_id, is_default_web, status) values (#{userId}, #{roleId}, 0, 1)")
    int insertRole(@org.apache.ibatis.annotations.Param("userId") Long userId, @org.apache.ibatis.annotations.Param("roleId") Long roleId);

    @org.apache.ibatis.annotations.Update("update sys_user set token_version = token_version + 1 where user_id = #{userId} and deleted = 0")
    int incrementTokenVersion(Long userId);
}
