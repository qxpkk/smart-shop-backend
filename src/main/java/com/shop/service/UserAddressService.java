package com.shop.service;

import com.shop.entity.UserAddress;

import java.util.List;

/**
 * 用户收货地址业务接口，负责地址的增删改查与默认地址维护。
 * 所有方法均以 userId 限定数据归属，调用方需保证 userId 来自登录上下文。
 */
public interface UserAddressService {

    /** 查询指定用户的全部收货地址，默认地址优先返回。 */
    List<UserAddress> list(Long userId);

    /** 查询指定用户的默认收货地址，没有则返回 null。 */
    UserAddress getDefault(Long userId);

    /** 查询指定用户下的某个地址详情；地址不存在或不属于该用户时抛出业务异常。 */
    UserAddress detail(Long userId, Long id);

    /**
     * 新增收货地址。
     * 若请求标记为默认，或该用户当前还没有任何地址，则自动将其设为默认，
     * 并把其他地址的默认标记清除。
     */
    UserAddress create(Long userId, UserAddress address);

    /** 修改指定地址；仅允许操作当前用户自己的地址，越权或不存在时抛业务异常。 */
    void update(Long userId, Long id, UserAddress address);

    /** 删除指定地址；仅允许操作当前用户自己的地址。 */
    void delete(Long userId, Long id);

    /** 将指定地址设为默认；同一用户至多一个默认地址，设置时会清除其他地址的默认标记。 */
    void setDefault(Long userId, Long id);
}