package com.cachingproxy.cache;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

/** Cấp đồng hồ giả cho integration test mà không mở rộng API chạy thật. */
public final class CacheTestSupport {
    private CacheTestSupport() {}

    public static CacheManager withClock(AtomicLong time) {
        return new CacheManager(100, Duration.ofSeconds(60), time::get);
    }
}
