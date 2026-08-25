package com.example.modules.auth.mapper;

import com.example.modules.auth.service.PermissionGrant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysPermissionMapper {
    @Select("""
            select p.permission_code as permissionCode, rp.data_scope as dataScope
            from sys_user_role ur
            join sys_role r on r.role_id = ur.role_id
            join sys_role_permission rp on rp.role_id = r.role_id
            join sys_permission p on p.permission_id = rp.permission_id
            where ur.user_id = #{userId} and r.role_code = #{roleCode}
              and ur.status = 1 and ur.deleted = 0
              and r.status = 1 and r.deleted = 0
              and rp.status = 1 and rp.deleted = 0
              and p.status = 1 and p.deleted = 0
            order by p.permission_id
            """)
    List<PermissionGrant> selectActiveGrants(Long userId, String roleCode);
}
