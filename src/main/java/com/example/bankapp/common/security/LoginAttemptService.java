package com.example.bankapp.common.security;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);

    private final Map<String, AttemptState> attempts = new ConcurrentHashMap<>();

    public boolean isBlocked(String key) {
        AttemptState state = attempts.get(key);
        if (state == null) {
            return false;
        }
        if (Instant.now().isAfter(state.windowStartedAt.plus(WINDOW))) {
            attempts.remove(key);
            return false;
        }
        return state.failedAttempts >= MAX_ATTEMPTS;
    }

    public void registerFailure(String key) {
        attempts.compute(key, (k, oldState) -> {
            Instant now = Instant.now();
            if (oldState == null || now.isAfter(oldState.windowStartedAt.plus(WINDOW))) {
                return new AttemptState(1, now);
            }
            return new AttemptState(oldState.failedAttempts + 1, oldState.windowStartedAt);
        });
    }

    public void registerSuccess(String key) {
        attempts.remove(key);
    }

    private record AttemptState(int failedAttempts, Instant windowStartedAt) {
    }
}
