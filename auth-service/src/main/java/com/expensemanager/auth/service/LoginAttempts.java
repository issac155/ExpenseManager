package com.expensemanager.auth.service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class LoginAttempts {

    private static final int MAX_FAILURES = 5;

    private static final Duration WINDOW
            = Duration.ofMinutes(15);

    private static final int MAX_TRACKED = 100_000;

    private record Entry(int failures, Instant since) {}

    private final ConcurrentHashMap<String, Entry> entries
            = new ConcurrentHashMap<>();

    public boolean isBlocked(String username) {

        Entry entry = entries.get(username);

        if (entry == null) {
            return false;
        }

        if (entry.since().plus(WINDOW).isBefore(Instant.now())) {
            entries.remove(username, entry);
            return false;
        }

        return entry.failures() >= MAX_FAILURES;
    }

    public void recordFailure(String username) {

        if (entries.size() > MAX_TRACKED) {
            entries.clear();
        }

        Instant now = Instant.now();

        entries.compute(username, (name, old)
                -> old == null
                || old.since().plus(WINDOW).isBefore(now)
                ? new Entry(1, now)
                : new Entry(old.failures() + 1, old.since())
        );
    }

    public void recordSuccess(String username) {

        entries.remove(username);
    }
}
