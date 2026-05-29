package io.github.andreipiatrou.perf.feeders;

import io.gatling.javaapi.core.CoreDsl;
import io.gatling.javaapi.core.FeederBuilder;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

public final class Feeders {

    private static final String[] TITLES = {
        "java", "spring", "test", "code", "design", "system", "data", "cloud", "kafka", "rest"
    };
    private static final String[] AUTHORS = {
        "bloch", "fowler", "martin", "evans", "humble", "kleppmann", "goetz", "hunt"
    };

    private Feeders() {}

    public static Iterator<Map<String, Object>> bookSearch() {
        return Stream.generate(() -> {
                    Map<String, Object> row = new HashMap<>();
                    row.put("title", TITLES[ThreadLocalRandom.current().nextInt(TITLES.length)]);
                    row.put("author", AUTHORS[ThreadLocalRandom.current().nextInt(AUTHORS.length)]);
                    return row;
                })
                .iterator();
    }

    // Monotonic ISBN suffix prevents 409 collisions across virtual users.
    public static Iterator<Map<String, Object>> uniqueBookPayload() {
        AtomicLong counter = new AtomicLong(System.currentTimeMillis() % 1_000_000_000L);
        return Stream.generate(() -> {
                    long n = counter.incrementAndGet();
                    Map<String, Object> row = new HashMap<>();
                    row.put("title", "Perf Book " + n);
                    row.put("author", "Perf Author " + (n % 100));
                    row.put("isbn", String.format("978%010d", n % 10_000_000_000L));
                    row.put("totalCopies", 1 + ThreadLocalRandom.current().nextInt(5));
                    return row;
                })
                .iterator();
    }

    public static FeederBuilder<Object> seededBookIds() {
        return CoreDsl.arrayFeeder(new Map[] {
                    Map.of("bookId", 1),
                    Map.of("bookId", 2),
                    Map.of("bookId", 3),
                    Map.of("bookId", 4),
                    Map.of("bookId", 5),
                    Map.of("bookId", 6),
                    Map.of("bookId", 7),
                    Map.of("bookId", 8)
                })
                .random();
    }
}
