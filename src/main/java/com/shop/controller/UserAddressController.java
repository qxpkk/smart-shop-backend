package com.shop.controller;

import com.shop.common.Result;
import com.shop.common.UserContext;
import com.shop.dto.UserAddressRequest;
import com.shop.entity.UserAddress;
import com.shop.service.UserAddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户收货地址接口：当前登录用户的地址增删改查与默认地址设置。
 * 所有操作均以登录用户身份执行，userId 由服务端从上下文获取，不接受前端传入。
 */
@RestController
@RequestMapping("/api/user/addresses")
@RequiredArgsConstructor
public class UserAddressController {

    private final UserAddressService addressService;

    /** 查询当前用户的全部收货地址。 */
    @GetMapping
    public Result<List<UserAddress>> list() {
        return Result.success(addressService.list(UserContext.getUserId()));
    }

    /** 查询当前用户的默认收货地址，没有则返回 null。 */
    @GetMapping("/default")
    public Result<UserAddress> defaultAddress() {
        return Result.success(addressService.getDefault(UserContext.getUserId()));
    }

    /** 新增收货地址；若请求标记为默认，或用户还没有任何地址，则自动设为默认。 */
    @PostMapping
    public Result<UserAddress> create(@Valid @RequestBody UserAddressRequest req) {
        return Result.success(addressService.create(UserContext.getUserId(), req.toEntity()));
    }

    /** 修改指定收货地址，仅允许操作当前用户自己的地址。 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody UserAddressRequest req) {
        addressService.update(UserContext.getUserId(), id, req.toEntity());
        return Result.success();
    }

    /** 删除指定收货地址，仅允许操作当前用户自己的地址。 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        addressService.delete(UserContext.getUserId(), id);
        return Result.success();
    }

    /** 将指定地址设为默认地址；同一用户至多一个默认地址。 */
    @PutMapping("/{id}/default")
    public Result<Void> setDefault(@PathVariable Long id) {
        addressService.setDefault(UserContext.getUserId(), id);
        return Result.success();
    }
}