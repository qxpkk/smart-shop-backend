package com.shop.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitCouponConfig {

    public static final String COUPON_EXCHANGE = "coupon.exchange";
    public static final String COUPON_RECEIVE_QUEUE = "coupon.receive.queue";
    public static final String COUPON_RECEIVE_KEY = "coupon.receive";

    // 死信相关常量
    public static final String COUPON_DLX_EXCHANGE = "coupon.dlx.exchange";
    public static final String COUPON_DLQ_QUEUE = "coupon.dlq.queue";
    public static final String COUPON_DLQ_KEY = "coupon.dlq";

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }

    @Bean
    public DirectExchange couponExchange() {
        return new DirectExchange(COUPON_EXCHANGE, true, false);
    }

    @Bean
    public Queue couponReceiveQueue() {
        return QueueBuilder.durable(COUPON_RECEIVE_QUEUE)
                .deadLetterExchange(COUPON_DLX_EXCHANGE)
                .deadLetterRoutingKey(COUPON_DLQ_KEY)
                .build();
    }

    @Bean
    public Binding couponReceiveBinding() {
        return BindingBuilder.bind(couponReceiveQueue())
                .to(couponExchange())
                .with(COUPON_RECEIVE_KEY);
    }

    // ========== 死信交换机、队列、绑定 ==========
    @Bean
    public DirectExchange couponDlxExchange() {
        return new DirectExchange(COUPON_DLX_EXCHANGE, true, false);
    }

    @Bean
    public Queue couponDlqQueue() {
        return QueueBuilder.durable(COUPON_DLQ_QUEUE).build();
    }

    @Bean
    public Binding couponDlqBinding() {
        return BindingBuilder.bind(couponDlqQueue())
                .to(couponDlxExchange())
                .with(COUPON_DLQ_KEY);
    }

}