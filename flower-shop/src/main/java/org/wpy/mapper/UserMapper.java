package org.wpy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.wpy.entity.User;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    /** 按账号查用户（登录用，故意不过滤逻辑删除，便于返回「账号已注销」） */
    @Select("SELECT * FROM `user` WHERE username = #{username} LIMIT 1")
    User selectByUsername(@Param("username") String username);

    /** 按手机号查用户 */
    @Select("SELECT * FROM `user` WHERE phone = #{phone} LIMIT 1")
    User selectByPhone(@Param("phone") String phone);
}
