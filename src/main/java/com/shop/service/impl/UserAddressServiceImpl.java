package com.shop.service.impl;

import com.shop.common.BusinessException;
import com.shop.entity.UserAddress;
import com.shop.mapper.UserAddressMapper;
import com.shop.service.UserAddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


/**
 * 用户收货地址业务实现：增删改查 + 默认地址唯一性维护。
 * 所有写操作都会校验地址归属，越权或不存在时抛出业务异常。
 */
@Service
@RequiredArgsConstructor
public class UserAddressServiceImpl implements UserAddressService {

    private final UserAddressMapper userAddressMapper;

    /** 查询指定用户的全部地址，默认地址排在最前。 */
    @Override
    public List<UserAddress> list(Long userId) {
        return userAddressMapper.selectByUser(userId);
    }

    /** 查询指定用户的默认地址，没有则返回 null。 */
    @Override
    public UserAddress getDefault(Long userId) {
        return userAddressMapper.selectDefault(userId);
    }

    /** 查询地址详情并校验归属；不存在或不属于该用户时抛 404。 */
    @Override
    public UserAddress detail(Long userId, Long id) {
        UserAddress userAddress = userAddressMapper.findByIdAndUser(id, userId);
        if (userAddress == null) {
            throw new BusinessException(404, "地址不存在");
        }
        return userAddress;
    }

    /** 新增地址；用户暂无地址或本次标记为默认时，自动设为默认并清除其他默认标记。 */
    @Override
    @Transactional
    public UserAddress create(Long userId, UserAddress address) {
        address.setUserId(userId);

        // 用户还没有任何地址，或本次标记为默认 → 设为默认并清掉其他默认标记
        boolean noAddress = userAddressMapper.selectByUser(userId).isEmpty();
        boolean wantDefault = Integer.valueOf(1).equals(address.getIsDefault());
        if (noAddress || wantDefault) {
            userAddressMapper.clearDefault(userId);
            address.setIsDefault(1);
        } else {
            address.setIsDefault(0);
        }

        userAddressMapper.insert(address);
        return address;
    }

    /**
     * 修改地址；先校验归属。
     * 只有“从非默认改为默认”时才清除其他默认标记，
     * 普通更新不允许把唯一的默认地址改成非默认，避免用户失去默认地址。
     */
    @Override
    @Transactional
    public void update(Long userId, Long id, UserAddress address) {
        UserAddress existing = detail(userId, id);   // 归属校验

        address.setId(id);
        address.setUserId(userId);

        // 若把本地址改为默认，先清掉其他默认标记
        if (Integer.valueOf(1).equals(address.getIsDefault())
                && !Integer.valueOf(1).equals(existing.getIsDefault())) {
            userAddressMapper.clearDefault(userId);
            address.setIsDefault(1);
        } else {
            // 不允许通过普通更新把唯一的默认地址改成非默认
            address.setIsDefault(existing.getIsDefault());
        }

        userAddressMapper.updateByIdAndUser(address);
    }

    /** 删除地址；若删的是默认地址且还有其他地址，则把剩余第一条自动设为默认。 */
    @Override
    @Transactional
    public void delete(Long userId, Long id) {
        UserAddress existing = detail(userId, id);   // 归属校验
        userAddressMapper.deleteByIdAndUser(id, userId);

        // 删的是默认地址，且还有别的地址 → 把剩下的第一条设为默认
        if (Integer.valueOf(1).equals(existing.getIsDefault())) {
            List<UserAddress> rest = userAddressMapper.selectByUser(userId);
            if (!rest.isEmpty()) {
                userAddressMapper.setDefault(rest.get(0).getId(), userId);
            }
        }
    }

    /** 设为默认地址；先校验归属，再清除该用户其他地址的默认标记后设置。 */
    @Override
    @Transactional
    public void setDefault(Long userId, Long id) {
        detail(userId, id);                          // 归属校验
        userAddressMapper.clearDefault(userId);
        userAddressMapper.setDefault(id, userId);
    }
}
