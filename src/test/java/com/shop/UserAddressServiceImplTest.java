package com.shop;

import com.shop.entity.UserAddress;
import com.shop.mapper.UserAddressMapper;
import com.shop.service.impl.UserAddressServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 收货地址归属校验和默认地址逻辑测试。
 */
@ExtendWith(MockitoExtension.class)
class UserAddressServiceImplTest {

    @Mock
    private UserAddressMapper userAddressMapper;

    @InjectMocks
    private UserAddressServiceImpl userAddressService;

    /** 地址详情必须按 id、userId 的正确顺序查询，避免把用户 ID 当作地址 ID。 */
    @Test
    void shouldFindAddressWithCorrectParameters() {
        UserAddress address = new UserAddress();
        address.setId(9L);
        address.setUserId(2L);
        when(userAddressMapper.findByIdAndUser(9L, 2L)).thenReturn(address);

        UserAddress result = userAddressService.detail(2L, 9L);

        assertSame(address, result);
        verify(userAddressMapper).findByIdAndUser(9L, 2L);
    }

    /** 用户添加第一个地址时应自动成为默认地址。 */
    @Test
    void shouldMakeFirstAddressDefault() {
        when(userAddressMapper.selectByUser(2L)).thenReturn(List.of());
        UserAddress address = new UserAddress();
        address.setReceiverName("测试用户");
        address.setIsDefault(0);

        userAddressService.create(2L, address);

        assertEquals(1, address.getIsDefault());
        verify(userAddressMapper).clearDefault(2L);
        verify(userAddressMapper).insert(address);
    }
}
