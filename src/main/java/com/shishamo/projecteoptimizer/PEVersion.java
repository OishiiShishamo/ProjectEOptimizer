package com.shishamo.projecteoptimizer;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Monotonic generation counter. Every knowledge/EMC mutation bumps it, so caches can be
 * invalidated without walking the 100k+ element sets they were built from.
 */
public final class PEVersion {
    private static final AtomicLong VERSION = new AtomicLong(1);

    private PEVersion() {}

    public static long get() {
        return VERSION.get();
    }

    public static void bump() {
        VERSION.incrementAndGet();
    }
}
