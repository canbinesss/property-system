package com.example.modules.auth.mapper;

import com.example.entity.system.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysRoleMapper {

    @Select("""
            select r.*
            from sys_role r
            join sys_user_role ur on ur.role_id = r.role_id
            where ur.user_id = #{userId}
              and ur.status = 1
              and ur.deleted = 0
              and r.status = 1
              and r.deleted = 0
            order by r.role_id
            """)
    List<SysRole> selectActiveRolesByUserId(Long userId);

    @Select("""
            select r.*
            from sys_role r
            join sys_user_role ur on ur.role_id = r.role_id
            where ur.user_id = #{userId}
              and ur.is_default_web = 1
              and ur.status = 1
              and ur.deleted = 0
              and r.role_type = 'WEB'
              and r.status = 1
              and r.deleted = 0
            order by r.role_id
            limit 1
            """)
    SysRole selectDefaultWebRole(Long userId);
}
