package com.example.modules.auth.mapper;

import com.example.entity.Admin;
import com.example.entity.Employee;
import com.example.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 认证与账号数据访问
 */
@Mapper
public interface LoginRegisterMapper {


    

    @Select("select * from user where username = #{username}")
    User selectByUsername(String username);

    @Select("select * from user where remark = #{remark}")
    User selectByRemark(String remark);

    @Select("select * from user where username = #{username}")
    User selectByUserid(String username);

    @Select("select * from user where phone = #{phone}")
    User selectByPhone(String phone);

    int insert(User  user);


    User selectUserData(Long userId);


    void uplastlogintime(Long userId);

    void UpdatePassword(User user);

    void updateAvatar(Long userId, String avatarUrl);

    void UpdateUserData(User user);

    @Select("select * from admin where username = #{username}")
    Admin selectByAdminname(String username);

    // Get all users
    List<User> selectAllUser(User user);

    @Select("select * from admin where username = #{username}")
    Admin getAdminByUsername(String username);

    List<User> selectUserApproval(User user);

    void passUser(String username);

    void refuseUser(Long userId,String remark);

    void muteUser(Long userId, String remark);

    void banUser(Long userId, String remark);
    
    Admin selectAdminByUsername(String username);
    
    void deleteUser(Long userId);
    
    void unmuteUser(Long userId);

    Employee selectEmployeeByUsername(String username);

    @Select("select * from employee where employee_id = #{id}")
    Employee selectEmployeeById(Long id);

    @Select("select * from user where status = 1")
    List<User> selectAllValidUsers();

    @Select("select * from admin where admin_id = #{adminId}")
    Admin selectAdminById(Long adminId);

    @Select("select token_version from user where user_id = #{id}")
    Integer selectUserTokenVersion(Long id);
    @Select("select token_version from admin where admin_id = #{id}")
    Integer selectAdminTokenVersion(Long id);
    @Select("select token_version from employee where employee_id = #{id}")
    Integer selectEmployeeTokenVersion(Long id);
    @org.apache.ibatis.annotations.Select("select username from user where user_id = #{id}")
    String selectUserUsername(Long id);
    @org.apache.ibatis.annotations.Select("select username from admin where admin_id = #{id}")
    String selectAdminUsername(Long id);
    @org.apache.ibatis.annotations.Select("select username from employee where employee_id = #{id}")
    String selectEmployeeUsername(Long id);
    default String selectUsernameBySubject(Long id, String role) {
        if ("ROLE_ADMIN".equals(role)) return selectAdminUsername(id);
        if ("ROLE_EMPLOYEE".equals(role)) return selectEmployeeUsername(id);
        return selectUserUsername(id);
    }
    @org.apache.ibatis.annotations.Update("update user set token_version = token_version + 1 where user_id = #{id}")
    int incrementUserTokenVersion(Long id);
    @org.apache.ibatis.annotations.Update("update admin set token_version = token_version + 1 where admin_id = #{id}")
    int incrementAdminTokenVersion(Long id);
    @org.apache.ibatis.annotations.Update("update employee set token_version = token_version + 1 where employee_id = #{id}")
    int incrementEmployeeTokenVersion(Long id);
    
    // 管理员密码相关方法
    void updateAdminPassword(Admin admin);
    
    // 管理员资料更新方法
    void updateAdminData(Admin admin);
    
    // 管理员头像更新方法
    void updateAdminAvatar(Long adminId, String avatarUrl);
}
