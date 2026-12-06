package com.shop;

import com.shop.service.CouponService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@SpringBootTest
class CouponConcurrencyTest {

    @Autowired
    private CouponService couponService;

    @Test
    void concurrentReceive() throws Exception {
        long couponId = 2L;
        int threads = 200;
        long minUserId = 1L;   // ← 换成你查到的
        long maxUserId = 202L; // ← 换成你查到的

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger soldOut = new AtomicInteger();
        AtomicInteger duplicate = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            long userId = minUserId + i;
            pool.submit(() -> {
                try {
                    start.await();          // 所有线程等同一信号，同时起跑
                    couponService.receive(userId, couponId);
                    success.incrementAndGet();
                } catch (Exception e) {
                    String msg = e.getMessage();
                    if (msg != null && msg.contains("已领完")) soldOut.incrementAndGet();
                    else if (msg != null && msg.contains("已领取")) duplicate.incrementAndGet();
                    // 其他异常忽略
                } finally {
                    done.countDown();
                }
            });
        }

        start.countDown();   // 发令枪
        done.await();
        pool.shutdown();

        System.out.println("=== 测试结果 ===");
        System.out.println("成功数 = " + success.get());      // 应 = 100
        System.out.println("已领完 = " + soldOut.get());      // 应 = 100
        System.out.println("重复领取 = " + duplicate.get());  // 应 = 0（不同 userId）
    }
}
