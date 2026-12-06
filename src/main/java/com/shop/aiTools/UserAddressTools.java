package com.shop.aiTools;

import com.shop.common.UserContext;
import com.shop.entity.UserAddress;
import com.shop.service.UserAddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 收货地址相关的 AI 工具，只提供只读能力。
 * 新增、修改、删除地址仍由前端 REST 接口完成，避免模型误操作。
 */
@Component
@RequiredArgsConstructor
public class UserAddressTools {

    private final UserAddressService addressService;

    @Tool(description = """
            查询当前登录用户保存的所有收货地址。只读操作。
            当用户要下单但没说明寄到哪个地址、或询问"我有哪些地址"、
            或说"寄到公司/家里"需要匹配地址时调用。
            返回结果包含每个地址的 id、标签（tag）、收货人、电话、详细地址、是否默认。
            """)
    public List<UserAddress> listMyAddresses() {
        return addressService.list(UserContext.getUserId());
    }

    @Tool(description = """
            查询当前登录用户的默认收货地址。只读操作。
            当用户要下单但没指定地址时，先调用此工具获取默认地址，
            把收货人、电话、地址复述给用户确认后再下单。
            返回 null 表示用户尚未保存默认地址，此时应询问用户收货信息。
            """)
    public UserAddress queryDefaultAddress() {
        return addressService.getDefault(UserContext.getUserId());
    }
}