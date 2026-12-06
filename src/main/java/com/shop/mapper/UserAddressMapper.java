package com.shop.mapper;

import com.shop.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserAddressMapper {

    List<UserAddress> selectByUser(@Param("userId") Long userId);

    UserAddress selectDefault(@Param("userId") Long userId);

    UserAddress findByIdAndUser(@Param("id") Long id, @Param("userId") Long userId);

    int insert(UserAddress address);

    int updateByIdAndUser(UserAddress address);

    int deleteByIdAndUser(@Param("id") Long id, @Param("userId") Long userId);

    // 设置默认：先把该用户所有地址置 0，再把指定地址置 1
    int clearDefault(@Param("userId") Long userId);
    int setDefault(@Param("id") Long id, @Param("userId") Long userId);
}
