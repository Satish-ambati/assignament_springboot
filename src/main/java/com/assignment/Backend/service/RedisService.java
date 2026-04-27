package com.assignment.Backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RedisService {

    private final StringRedisTemplate redisTemplate;


    public void incrementVirality(Long postId, int score) {
        String key = "post:" + postId + ":virality_score";
        redisTemplate.opsForValue().increment(key, score);
    }


    public Long incrementBotCount(Long postId) {
        String key = "post:" + postId + ":bot_count";
        return redisTemplate.opsForValue().increment(key);
    }


    public boolean isCooldownActive(Long botId, Long userId) {
        String key = "cooldown:bot_" + botId + ":human_" + userId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }


    public void setCooldown(Long botId, Long userId) {
        String key = "cooldown:bot_" + botId + ":human_" + userId;
        redisTemplate.opsForValue().set(key, "1", Duration.ofMinutes(10));
    }

    public boolean isUserInCooldown(Long userId) {
        String key = "user:" + userId + ":notif_cooldown";
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public void setUserCooldown(Long userId) {
        String key = "user:" + userId + ":notif_cooldown";
        redisTemplate.opsForValue().set(key, "1", Duration.ofMinutes(15));
    }

    public void pushNotification(Long userId, String message) {
        String key = "user:" + userId + ":pending_notifs";
        redisTemplate.opsForList().rightPush(key, message);
    }

    public List<String> getNotifications(Long userId) {
        String key = "user:" + userId + ":pending_notifs";
        return redisTemplate.opsForList().range(key, 0, -1);
    }

    public void clearNotifications(Long userId) {
        String key = "user:" + userId + ":pending_notifs";
        redisTemplate.delete(key);
    }
}
