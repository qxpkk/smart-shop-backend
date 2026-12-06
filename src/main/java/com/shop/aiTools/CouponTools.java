package com.shop.aiTools;

import com.shop.common.UserContext;
import com.shop.service.CouponService;
import com.shop.vo.MineCouponVO;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CouponTools {

    private final CouponService couponService;

    @Tool(description = "查询当前登录用户已领取的优惠券列表。只读操作，不会领取或修改任何优惠券。当用户询问“我有哪些优惠券”“我的券”“能用什么券”时调用。")
    public List<MineCouponVO> queryMyCoupons() {
        Long userId = UserContext.getUserId();
        return couponService.mine(userId);
    }
}
