package com.shop.service.impl;

import com.shop.common.BusinessException;
import com.shop.config.RabbitCouponConfig;
import com.shop.dto.CouponReceiveMessage;
import com.shop.dto.CouponRequest;
import com.shop.entity.Coupon;
import com.shop.mapper.CouponMapper;
import com.shop.mapper.UserCouponMapper;
import com.shop.service.CouponService;
import com.shop.vo.MineCouponVO;
import com.shop.vo.PageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 优惠券业务实现。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CouponServiceImpl implements CouponService {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;
    private final StringRedisTemplate redisTemplate;
    private final RabbitTemplate rabbitTemplate;

    private static final DateTimeFormatter DTF = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final String STOCK_PREFIX    = "coupon:stock:";
    private static final String INFO_PREFIX     = "coupon:info:";
    private static final String RECEIVED_PREFIX = "coupon:received:";

    /** 按状态分页查询优惠券。 */
    @Override
    public PageResult<Coupon> page(int page, int size, Integer status) {
        int offset = (page - 1) * size;
        long total = couponMapper.count(status);
        return PageResult.of(total, couponMapper.selectPage(status, offset, size));
    }

    /** 查询优惠券详情，不存在时抛出 404 业务异常。 */
    @Override
    public Coupon detail(Long id) {
        Coupon coupon = couponMapper.findById(id);
        if (coupon == null) {
            throw new BusinessException(404, "优惠券不存在");
        }
        return coupon;
    }

    /** 创建优惠券并返回数据库中的完整记录。 */
    @Override
    @Transactional
    public Coupon create(CouponRequest request) {
        //校验时间区间、折扣范围
        validateCoupon(request);
        Coupon coupon = toEntity(request);
        couponMapper.insert(coupon);
        preloadCoupon(coupon.getId());
        return couponMapper.findById(coupon.getId());
    }

    /** 更新前先校验优惠券存在及活动参数。 */
    @Override
    @Transactional
    public Coupon update(Long id, CouponRequest request) {
        detail(id);
        //校验时间区间、折扣范围
        validateCoupon(request);
        Coupon coupon = toEntity(request);
        coupon.setId(id);
        couponMapper.update(coupon);
        Coupon saved = couponMapper.findById(id);
        refreshCoupon(id);
        return saved;
    }

    /** 删除指定优惠券。 */
    @Override
    @Transactional
    public void delete(Long id) {
        detail(id);
        couponMapper.deleteById(id);

        deleteCouponCache(id);
        
    }


    /** 初始化预热：库存 setIfAbsent，不覆盖已扣值 */
    private void preloadCoupon(Long couponId) {
        Coupon c = couponMapper.findById(couponId);
        if (c == null) return;
        String stockKey = STOCK_PREFIX + couponId;
        String infoKey  = INFO_PREFIX + couponId;

        redisTemplate.opsForValue().setIfAbsent(stockKey, String.valueOf(c.getStock()));
        redisTemplate.opsForHash().putAll(infoKey, buildInfo(c));
    }

    /** 管理端改库存/状态后强制刷新 */
    private void refreshCoupon(Long couponId) {
        Coupon c = couponMapper.findById(couponId);
        if (c == null) { deleteCouponCache(couponId); return; }
        redisTemplate.opsForValue().set(STOCK_PREFIX + couponId, String.valueOf(c.getStock()));
        redisTemplate.opsForHash().putAll(INFO_PREFIX + couponId, buildInfo(c));

        // received Set 设 TTL（活动结束 + 1 天）
        long ttl = Duration.between(LocalDateTime.now(), c.getEndTime()).getSeconds() + 86400;
        redisTemplate.expire(RECEIVED_PREFIX + couponId, Duration.ofSeconds(Math.max(ttl, 3600)));
    }

    private void deleteCouponCache(Long couponId) {
        redisTemplate.delete(List.of(
                STOCK_PREFIX + couponId, INFO_PREFIX + couponId, RECEIVED_PREFIX + couponId));
    }

    private Map<String, String> buildInfo(Coupon c) {
        return Map.of(
                "status",    String.valueOf(c.getStatus()),
                "startTime", c.getStartTime().format(DTF),
                "endTime",   c.getEndTime().format(DTF)
        );
    }

    /**
     * 启动预热
     */
    @EventListener(ApplicationReadyEvent.class)
    public void warmUpOnStartup() {
        List<Coupon> active = couponMapper.selectActive();
        for (Coupon c : active) {
            preloadCoupon(c.getId());   // setIfAbsent，不覆盖已扣值，安全
        }
        log.info("优惠券库存预热完成，共 {} 张", active.size());
    }

    /**
     * 领取流程依次校验状态、时间、库存和重复领取，
     * 再通过条件更新原子扣减库存并写入领券记录。
     */
    @Override
    public void receive(Long userId, Long couponId) {
        // ① 校验
        Coupon coupon = getCouponFromCache(couponId);
        LocalDateTime now = LocalDateTime.now();
        if (coupon.getStatus() == null || coupon.getStatus() != 1) {
            throw new BusinessException("该优惠券已停止领取");
        }
        if (now.isBefore(coupon.getStartTime())) throw new BusinessException("该优惠券尚未开始领取");
        if (now.isAfter(coupon.getEndTime()))     throw new BusinessException("该优惠券已过期");

        // ② Redis 原子扣减
        Long result = redisTemplate.execute(RECEIVE_SCRIPT,
                List.of(STOCK_PREFIX + couponId, RECEIVED_PREFIX + couponId),
                String.valueOf(userId));
        if (result == null)  throw new BusinessException("系统繁忙，请稍后重试");
        if (result == -1L)   throw new BusinessException("您已领取过该优惠券");
        if (result == 0L)    throw new BusinessException("该优惠券已领完");

        // ③ 异步落库：发送消息，不再同步写 DB
        try {
            CouponReceiveMessage msg = new CouponReceiveMessage(userId, couponId, now);
            rabbitTemplate.convertAndSend(
                    RabbitCouponConfig.COUPON_EXCHANGE,
                    RabbitCouponConfig.COUPON_RECEIVE_KEY,
                    msg
            );
            log.info("领券消息已发送 userId={} couponId={}", userId, couponId);
        } catch (Exception e) {
            // 消息发送失败：必须回滚 Redis，否则用户券被扣了却没落库
            safeRollback(couponId, userId);
            log.error("领券消息发送失败，已回滚 Redis userId={} couponId={}", userId, couponId, e);
            throw new BusinessException("系统繁忙，请稍后重试");
        }
    }

    /** 补偿失败只记日志 */
    private void safeRollback(Long couponId, Long userId) {
        int maxRetries = 3;
        for (int i = 1; i <= maxRetries; i++) {
            try {
                redisTemplate.execute(ROLLBACK_SCRIPT,
                        List.of(STOCK_PREFIX + couponId, RECEIVED_PREFIX + couponId),
                        String.valueOf(userId));
                return;   // 成功
            } catch (Exception e) {
                log.warn("Redis 补偿失败，第 {}/{} 次 couponId={} userId={}",
                        i, maxRetries, couponId, userId, e);
                if (i == maxRetries) {
                    // 最终失败：明确告警，人工补偿依据
                    log.error("[需人工补偿] couponId={} userId={} 原因=Redis补偿失败，库存少1，需手动 INCR",
                            couponId, userId);
                }
            }
        }
    }

    private Coupon getCouponFromCache(Long couponId) {
        String infoKey = INFO_PREFIX + couponId;
        Map<Object, Object> info = redisTemplate.opsForHash().entries(infoKey);
        if (!info.isEmpty()) {
            return buildFromCache(couponId, info);
        }

        // 未命中 → 单飞回源
        String lockKey = "coupon:load:lock:" + couponId;
        Boolean locked = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, "1", Duration.ofSeconds(3));

        if (Boolean.TRUE.equals(locked)) {
            try {
                // 双重检查
                info = redisTemplate.opsForHash().entries(infoKey);
                if (!info.isEmpty()) return buildFromCache(couponId, info);

                Coupon c = couponMapper.findById(couponId);
                if (c == null) throw new BusinessException(404, "优惠券不存在");
                preloadCoupon(couponId);
                return c;
            } finally {
                redisTemplate.delete(lockKey);
            }
        }

        // 没抢到锁：直接拒绝，让用户重试
        log.warn("缓存重建中，拒绝请求 couponId={}", couponId);
        throw new BusinessException("系统繁忙，请稍后重试");
    }

    private Coupon buildFromCache(Long couponId, Map<Object, Object> info) {
        Coupon c = new Coupon();
        c.setId(couponId);
        c.setStatus(Integer.valueOf((String) info.get("status")));
        c.setStartTime(LocalDateTime.parse((String) info.get("startTime"), DTF));
        c.setEndTime(LocalDateTime.parse((String) info.get("endTime"), DTF));
        return c;
    }

//    失败补偿
    private static final DefaultRedisScript<Long> ROLLBACK_SCRIPT = new DefaultRedisScript<>();
    static {
        ROLLBACK_SCRIPT.setScriptText("""
        if redis.call('SREM', KEYS[2], ARGV[1]) == 1 then
        redis.call('INCR', KEYS[1])            -- 库存 +1，撤销 RECEIVE_SCRIPT 的 DECR  -- 从已领集合移除该用户，撤销 SADD
        return 1
        end
        return 0
        """);
        ROLLBACK_SCRIPT.setResultType(Long.class);
    }

//    扣减库存
    private static final DefaultRedisScript<Long> RECEIVE_SCRIPT = new DefaultRedisScript<>();
    static {
        RECEIVE_SCRIPT.setScriptText("""
        if redis.call('SISMEMBER', KEYS[2], ARGV[1]) == 1 then
            return -1
        end
        local stock = tonumber(redis.call('GET', KEYS[1]))
        if stock == nil or stock <= 0 then
            return 0
        end
        redis.call('DECR', KEYS[1])
        redis.call('SADD', KEYS[2], ARGV[1])
        return 1
        """);
        RECEIVE_SCRIPT.setResultType(Long.class);
    }

    /** 先同步过期状态，再返回当前用户全部优惠券。 */
    @Override
    @Transactional
    public List<MineCouponVO> mine(Long userId) {
        userCouponMapper.markExpired(userId);
        return userCouponMapper.selectMine(userId);
    }

    /** 将请求 DTO 转换为优惠券实体。 */
    private Coupon toEntity(CouponRequest request) {
        Coupon coupon = new Coupon();
        coupon.setName(request.getName().trim());
        coupon.setType(request.getType());
        coupon.setThreshold(request.getThreshold());
        coupon.setDiscount(request.getDiscount());
        coupon.setStartTime(request.getStartTime());
        coupon.setEndTime(request.getEndTime());
        coupon.setStock(request.getStock());
        coupon.setStatus(request.getStatus());
        return coupon;
    }

    /** 校验时间区间以及折扣券额度范围。 */
    private void validateCoupon(CouponRequest request) {
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }
        if ("折扣".equals(request.getType())
                && request.getDiscount().compareTo(new BigDecimal("10")) > 0) {
            throw new BusinessException("折扣额度不能高于 10 折");
        }
    }
}
