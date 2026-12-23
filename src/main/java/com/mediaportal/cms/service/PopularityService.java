package com.mediaportal.cms.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import com.mediaportal.cms.dto.PopularContentItem;
import com.mediaportal.cms.entity.Article;
import com.mediaportal.cms.entity.Podcast;
import com.mediaportal.cms.entity.Video;
import com.mediaportal.cms.repository.ArticleRepository;
import com.mediaportal.cms.repository.PodcastRepository;
import com.mediaportal.cms.repository.VideoRepository;

/**
 * Сервис для подсчёта просмотров и получения топа популярного контента за текущий час.
 * Использует структуру данных Sorted Set (ZSET) в Redis.
 */
@Service
public class PopularityService {

    public static final String TYPE_ARTICLE = "ARTICLE";
    public static final String TYPE_VIDEO = "VIDEO";
    public static final String TYPE_PODCAST = "PODCAST";

    private static final String KEY_PREFIX = "popular:";
    private static final DateTimeFormatter HOUR_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH");
    private static final int DEFAULT_LIMIT = 10;
    private static final int MAX_LIMIT = 50;

    private final StringRedisTemplate redisTemplate;
    private final ArticleRepository articleRepository;
    private final VideoRepository videoRepository;
    private final PodcastRepository podcastRepository;
    private final long keyTtlHours;

    public PopularityService(
            StringRedisTemplate redisTemplate,
            ArticleRepository articleRepository,
            VideoRepository videoRepository,
            PodcastRepository podcastRepository,
            @Value("${app.popularity.key-ttl-hours:2}") long keyTtlHours) {
        this.redisTemplate = redisTemplate;
        this.articleRepository = articleRepository;
        this.videoRepository = videoRepository;
        this.podcastRepository = podcastRepository;
        this.keyTtlHours = keyTtlHours;
    }

    /**
     * Увеличивает счётчик просмотров материала на 1 в рейтинге за текущий час.
     */
    public void recordView(String contentType, Long contentId) {
        String key = buildCurrentHourKey();
        String member = buildMember(contentType, contentId);

        redisTemplate.opsForZSet().incrementScore(key, member, 1.0);
        redisTemplate.expire(key, Duration.ofHours(keyTtlHours));
    }

    /**
     * Удаляет материал из рейтинга за текущий час (вызывается после удаления из БД).
     */
    public void removeContent(String contentType, Long contentId) {
        String key = buildCurrentHourKey();
        String member = buildMember(contentType, contentId);

        redisTemplate.opsForZSet().remove(key, member);
    }

    /**
     * Возвращает список самых популярных материалов за текущий час.
     */
    public List<PopularContentItem> getTopPopular(int limit) {
        int safeLimit = limit;
        if (safeLimit < 1) {
            safeLimit = DEFAULT_LIMIT;
        } else if (safeLimit > MAX_LIMIT) {
            safeLimit = MAX_LIMIT;
        }

        String key = buildCurrentHourKey();
        Set<ZSetOperations.TypedTuple<String>> tuples =
                redisTemplate.opsForZSet().reverseRangeWithScores(key, 0, safeLimit - 1);

        List<PopularContentItem> result = new ArrayList<>();
        if (tuples == null || tuples.isEmpty()) {
            return result;
        }

        for (ZSetOperations.TypedTuple<String> tuple : tuples) {
            String value = tuple.getValue();
            if (value == null) {
                continue;
            }

            // Ожидаемый формат элемента в Redis: "TYPE:ID", например "ARTICLE:1"
            String[] parts = value.split(":");
            if (parts.length != 2) {
                continue;
            }

            String contentType = parts[0];
            Long contentId;
            try {
                contentId = Long.parseLong(parts[1]);
            } catch (NumberFormatException ex) {
                continue;
            }

            String title = findTitle(contentType, contentId);
            if (title == null) {
                continue;
            }

            long views = tuple.getScore() != null ? tuple.getScore().longValue() : 0L;
            result.add(new PopularContentItem(contentType, contentId, title, views));
        }

        return result;
    }

    private String findTitle(String contentType, Long contentId) {
        switch (contentType) {
            case TYPE_ARTICLE:
                return articleRepository.findById(contentId)
                        .map(Article::getTitle)
                        .orElse(null);
            case TYPE_VIDEO:
                return videoRepository.findById(contentId)
                        .map(Video::getTitle)
                        .orElse(null);
            case TYPE_PODCAST:
                return podcastRepository.findById(contentId)
                        .map(Podcast::getTitle)
                        .orElse(null);
            default:
                return null;
        }
    }

    private String buildCurrentHourKey() {
        return KEY_PREFIX + LocalDateTime.now().format(HOUR_FORMATTER);
    }

    private String buildMember(String contentType, Long contentId) {
        return contentType + ":" + contentId;
    }
}