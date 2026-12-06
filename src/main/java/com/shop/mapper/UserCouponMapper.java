package com.shop.mapper;

import com.shop.entity.UserCoupon;
import com.shop.vo.MineCouponVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户领券记录数据访问接口。
 */
public interface UserCouponMapper {

    /** 判断当前用户是否已经领取过指定优惠券。 */
    int countByUserAndCoupon(@Param("userId") Long userId, @Param("couponId") Long couponId);

    /** 新增领券记录。 */
    int insert(UserCoupon userCoupon);

    /** 将当前用户已超过有效期的未使用券批量标记为已过期。 */
    int markExpired(@Param("userId") Long userId);

    /** 联表查询当前用户的优惠券列表。 */
    List<MineCouponVO> selectMine(@Param("userId") Long userId);

    /** 查询当前用户指定的一张优惠券，用于下单校验。 */
    MineCouponVO findMineById(@Param("userId") Long userId,
                              @Param("id") Long id);

    /** 将未使用优惠券标记为已使用。 */
    int markUsed(@Param("userId") Long userId, @Param("id") Long id);

    /** 取消订单时将已使用优惠券恢复为未使用。 */
    int restore(@Param("userId") Long userId, @Param("id") Long id);

    UserCoupon findByUserAndCoupon(@Param("userId") Long userId,
                                   @Param("couponId") Long couponId);
}
