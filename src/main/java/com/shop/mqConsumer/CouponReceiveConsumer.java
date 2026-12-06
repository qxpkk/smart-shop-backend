package com.shop.mqConsumer;

import com.shop.config.RabbitCouponConfig;
import com.shop.dto.CouponReceiveMessage;
import com.shop.entity.UserCoupon;
import com.shop.mapper.CouponMapper;
import com.shop.mapper.UserCouponMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class CouponReceiveConsumer {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;

    @RabbitListener(queues = RabbitCouponConfig.COUPON_RECEIVE_QUEUE)
    @Transactional
    public void handle(CouponReceiveMessage msg) {
        Long userId = msg.getUserId();
        Long couponId = msg.getCouponId();

        UserCoupon uc = new UserCoupon();
        uc.setUserId(userId);
        uc.setCouponId(couponId);
        uc.setStatus("未使用");
        uc.setReceiveTime(msg.getReceiveTime());

        // ① 先插入，唯一索引拦重复
        try {
            userCouponMapper.insert(uc);
        } catch (DuplicateKeyException e) {
            // 重复消息：已领过，正常 ack，不重试，不碰库存
            log.warn("重复消息，已忽略 userId={} couponId={}", userId, couponId);
            return;
        }

        // ② 插入成功才扣库存，WHERE stock > 0 防超卖
        int rows = couponMapper.decrementStock(couponId);
        if (rows == 0) {
            // DB 库存不足：抛异常让事务回滚（撤销刚才的 insert），MQ 重试/进死信
            throw new RuntimeException("DB库存不足 userId=" + userId + " couponId=" + couponId);
        }

        log.info("异步落库成功 userId={} couponId={}", userId, couponId);
    }
}
