package com.shop.mapper;

import com.shop.entity.Coupon;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 优惠券数据访问接口。
 */
public interface CouponMapper {

    /** 统计符合状态条件的优惠券数量。 */
    long count(@Param("status") Integer status);

    /** 查询当前页优惠券。 */
    List<Coupon> selectPage(@Param("status") Integer status,
                            @Param("offset") int offset,
                            @Param("size") int size);

    /** 查询优惠券详情。 */
    Coupon findById(@Param("id") Long id);

    /** 新增优惠券。 */
    int insert(Coupon coupon);

    /** 更新优惠券。 */
    int update(Coupon coupon);

    /** 删除优惠券。 */
    int deleteById(@Param("id") Long id);

    /** 原子扣减库存，返回 0 表示库存不足或券已停用。 */
    int decrementStock(@Param("id") Long id);

    List<Coupon> selectActive();
}
