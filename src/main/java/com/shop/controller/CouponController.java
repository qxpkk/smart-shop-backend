package com.shop.controller;

import com.shop.common.Result;
import com.shop.common.AuthorizationUtils;
import com.shop.common.UserContext;
import com.shop.dto.CouponRequest;
import com.shop.entity.Coupon;
import com.shop.service.CouponService;
import com.shop.vo.MineCouponVO;
import com.shop.vo.PageResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 优惠券 RESTful 接口，包含管理和用户领券功能。
 */
@Validated
@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    /** 按状态分页查询优惠券。 */
    @GetMapping
    public Result<PageResult<Coupon>> page(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) Integer status) {
        return Result.success(couponService.page(page, size, status));
    }

    /** 查询当前用户领取的优惠券。 */
    @GetMapping("/mine")
    public Result<List<MineCouponVO>> mine() {
        return Result.success(couponService.mine(UserContext.getUserId()));
    }

    /** 查询优惠券详情。 */
    @GetMapping("/{id}")
    public Result<Coupon> detail(@PathVariable Long id) {
        return Result.success(couponService.detail(id));
    }

    /** 创建优惠券。 */
    @PostMapping
    public Result<Coupon> create(@Valid @RequestBody CouponRequest request) {
        AuthorizationUtils.requireAdmin("新增优惠券");
        return Result.success(couponService.create(request));
    }

    /** 修改优惠券。 */
    @PutMapping("/{id}")
    public Result<Coupon> update(@PathVariable Long id,
                                 @Valid @RequestBody CouponRequest request) {
        AuthorizationUtils.requireAdmin("修改优惠券");
        return Result.success(couponService.update(id, request));
    }

    /** 删除优惠券。 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        AuthorizationUtils.requireAdmin("删除优惠券");
        couponService.delete(id);
        return Result.success();
    }

    /** 当前用户领取指定优惠券。 */
    @PostMapping("/{id}/receive")
    public Result<Void> receive(@PathVariable Long id) {
        couponService.receive(UserContext.getUserId(), id);
        return Result.success();
    }
}
