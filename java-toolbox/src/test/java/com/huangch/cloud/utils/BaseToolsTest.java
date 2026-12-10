package com.huangch.cloud.utils;

import com.huangch.cloud.utils.date.DateUtils;
import com.huangch.cloud.utils.retry.RetryUtils;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BaseToolsTest {

    @Test
    void dateConversionPreservesLocalDateTime() {
        LocalDateTime time = LocalDateTime.of(2026, 12, 9, 12, 30, 45);

        assertEquals(time, DateUtils.toLocalDateTime(DateUtils.toDate(time)));
    }

    @Test
    void retriesUntilSuccessful() {
        AtomicInteger attempts = new AtomicInteger();
        Supplier<String> task = () -> {
            if (attempts.incrementAndGet() < 3) {
                throw new IllegalStateException("not ready");
            }
            return "ok";
        };

        assertEquals("ok", RetryUtils.retry(task, 3, IllegalStateException.class));
        assertEquals(3, attempts.get());
    }

    @Test
    void doesNotRetryOtherExceptions() {
        AtomicInteger attempts = new AtomicInteger();
        Supplier<String> task = () -> {
            attempts.incrementAndGet();
            throw new IllegalArgumentException("invalid input");
        };

        assertThrows(IllegalArgumentException.class,
                () -> RetryUtils.retry(task, 3, IllegalStateException.class));
        assertEquals(1, attempts.get());
    }
}
