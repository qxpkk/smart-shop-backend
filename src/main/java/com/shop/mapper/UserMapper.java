package com.shop.mapper;

import com.shop.entity.User;
import org.apache.ibatis.annotations.Param;

/**
 * 用户数据访问接口，SQL 位于 UserMapper.xml。
 */
public interface UserMapper {

    /** 按用户名查询用户，用于注册查重和登录校验。 */
    User findByUsername(@Param("username") String username);

    /** 按主键查询用户。 */
    User findById(@Param("id") Long id);

    /** 新增用户并回填自增主键。 */
    int insert(User user);
}
