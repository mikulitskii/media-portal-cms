package com.mediaportal.cms.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.DefaultTypedTuple;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import com.mediaportal.cms.dto.PopularContentItem;
import com.mediaportal.cms.entity.Article;
import com.mediaportal.cms.entity.Video;
import com.mediaportal.cms.repository.ArticleRepository;
import com.mediaportal.cms.repository.PodcastRepository;
import com.mediaportal.cms.repository.VideoRepository;

/**
 * Модульные тесты для PopularityService (подсчёт просмотров и рейтинг в Redis Sorted Set).
 */
@ExtendWith(MockitoExtension.class)
class PopularityServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ZSetOperations<String, String> zSetOperations;

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private VideoRepository videoRepository;

    @Mock
    private PodcastRepository podcastRepository;

    private PopularityService popularityService;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);
        popularityService = new PopularityService(
                redisTemplate,
                articleRepository,
                videoRepository,
                podcastRepository,
                2L
        );
    }

    @Test
    void recordView_shouldIncrementScoreAndSetTtl() {
        popularityService.recordView(PopularityService.TYPE_ARTICLE, 1L);

        verify(zSetOperations).incrementScore(anyString(), eq("ARTICLE:1"), eq(1.0));
        verify(redisTemplate).expire(anyString(), eq(Duration.ofHours(2)));
    }

    @Test
    void removeContent_shouldRemoveMemberFromZSet() {
        popularityService.removeContent(PopularityService.TYPE_VIDEO, 4L);

        verify(zSetOperations).remove(anyString(), eq("VIDEO:4"));
    }

    @Test
    void getTopPopular_shouldReturnSortedItemsWithTitles() {
        Set<ZSetOperations.TypedTuple<String>> tuples = new LinkedHashSet<>();
        tuples.add(new DefaultTypedTuple<>("VIDEO:2", 15.0));
        tuples.add(new DefaultTypedTuple<>("ARTICLE:1", 7.0));

        when(zSetOperations.reverseRangeWithScores(anyString(), eq(0L), eq(9L))).thenReturn(tuples);

        Video video = new Video("Популярное видео", "https://cdn.example.com/v2.mp4", 600);
        video.setId(2L);
        when(videoRepository.findById(2L)).thenReturn(Optional.of(video));

        Article article = new Article("Популярная статья", "Текст", "Автор", LocalDateTime.now());
        article.setId(1L);
        when(articleRepository.findById(1L)).thenReturn(Optional.of(article));

        List<PopularContentItem> top = popularityService.getTopPopular(10);

        assertEquals(2, top.size());
        assertEquals("VIDEO", top.get(0).getContentType());
        assertEquals(2L, top.get(0).getContentId());
        assertEquals("Популярное видео", top.get(0).getTitle());
        assertEquals(15L, top.get(0).getViews());

        assertEquals("ARTICLE", top.get(1).getContentType());
        assertEquals(1L, top.get(1).getContentId());
        assertEquals(7L, top.get(1).getViews());
    }
}