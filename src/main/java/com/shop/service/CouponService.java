package com.shop.service;

import com.shop.dto.CouponRequest;
import com.shop.entity.Coupon;
import com.shop.vo.MineCouponVO;
import com.shop.vo.PageResult;

import java.util.List;

/**
 * 优惠券业务服务，包含管理端 CRUD 和用户领取逻辑。
 */
public interface CouponService {

    /** 按状态分页查询优惠券。 */
    PageResult<Coupon> page(int page, int size, Integer status);

    /** 查询优惠券详情。 */
    Coupon detail(Long id);

    /** 新增优惠券。 */
    Coupon create(CouponRequest request);

    /** 修改优惠券。 */
    Coupon update(Long id, CouponRequest request);

    /** 删除优惠券。 */
    void delete(Long id);

    /** 校验有效期、库存和重复领取后发放优惠券。 */
    void receive(Long userId, Long couponId);

    /** 查询当前用户的优惠券，并同步过期状态。 */
    List<MineCouponVO> mine(Long userId);
}
