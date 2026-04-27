package com.assignment.Backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class NotificationScheduler {

    private final StringRedisTemplate redisTemplate;

    // Runs every 5 minutes
    @Scheduled(fixedRate = 300000)
    public void processNotifications() {

        // Get all keys matching pattern
        Set<String> keys = redisTemplate.keys("user:*:pending_notifs");

        if (keys == null || keys.isEmpty()) return;

        for (String key : keys) {

            List<String> messages = redisTemplate.opsForList().range(key, 0, -1);

            if (messages == null || messages.isEmpty()) continue;

            int count = messages.size();

            // Extract userId from key
            String userId = key.split(":")[1];

            System.out.println(
                    "Summarized Notification for User " + userId +
                            ": " + messages.get(0) + " and " + (count - 1) + " others."
            );

            // Clear notifications
            redisTemplate.delete(key);
        }
    }
}