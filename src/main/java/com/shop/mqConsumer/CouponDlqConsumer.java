package com.shop.mqConsumer;

import com.shop.config.RabbitCouponConfig;
import com.shop.dto.CouponReceiveMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 领券死信消费者：接收重试耗尽后进入死信队列的消息，记录告警，供人工补偿。
 * 注意：这里不能抛异常，否则死信消息会在死信队列里循环。
 */
@Component
@Slf4j
public class CouponDlqConsumer {

    @RabbitListener(queues = RabbitCouponConfig.COUPON_DLQ_QUEUE)
    public void handleDlq(CouponReceiveMessage msg) {
        log.error("[死信] 领券落库失败，需人工处理 userId={} couponId={} receiveTime={}",
                msg.getUserId(), msg.getCouponId(), msg.getReceiveTime());

        // 生产环境可在这里做：
        // 1. 写入告警表（如 coupon_fail_log），带消息内容和失败时间；
        // 2. 发钉钉/邮件/企业微信通知；
        // 3. 落库供后台人工补偿页面查询。
    }
}
