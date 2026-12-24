package ru.media.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import ru.media.dto.PopularItem;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PopularityService {
    private final StringRedisTemplate redis;

    private String key() {
        return "views:" + Instant.now().truncatedTo(ChronoUnit.HOURS);
    }

    public void view(String type, long id) {
        String key = key();
        redis.opsForZSet().incrementScore(key, type + "/" + id, 1);
        redis.expire(key, Duration.ofHours(1));
    }

    public void remove(String type, long id) {
        redis.opsForZSet().remove(key(), type + "/" + id);
    }

    public List<PopularItem> top() {
        return redis.opsForZSet().reverseRangeWithScores(key(), 0, 9).stream()
                .map(item -> new PopularItem("/api/" + item.getValue(), item.getScore().longValue()))
                .toList();
    }
}
