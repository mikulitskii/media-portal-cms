package com.mediaportal.cms.integration;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.hasSize;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mediaportal.cms.dto.ArticleRequest;
import com.mediaportal.cms.dto.PodcastEpisodeRequest;
import com.mediaportal.cms.dto.PodcastRequest;
import com.mediaportal.cms.dto.VideoRequest;
import com.mediaportal.cms.repository.ArticleRepository;
import com.mediaportal.cms.repository.PodcastRepository;
import com.mediaportal.cms.repository.VideoRepository;

/**
 * Интеграционные тесты приложения с реальными контейнерами PostgreSQL (и миграциями Flyway) и Redis.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class MediaPortalIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void registerRedisProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private PodcastRepository podcastRepository;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @BeforeEach
    void cleanUp() {
        articleRepository.deleteAll();
        videoRepository.deleteAll();
        podcastRepository.deleteAll();

        Set<String> keys = redisTemplate.keys("*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    @Test
    void articleCrudAndCacheEviction_shouldWorkEndToEnd() throws Exception {
        ArticleRequest createRequest = new ArticleRequest(
                "Запуск Spring Boot в Docker",
                "Пошаговое руководство по контейнеризации приложения.",
                "Иван Петров",
                LocalDateTime.of(2026, 12, 19, 12, 0)
        );

        // 1. Создание статьи
        MvcResult createResult = mockMvc.perform(post("/api/v1/articles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Запуск Spring Boot в Docker"))
                .andReturn();

        Long articleId = extractId(createResult);

        // 2. Чтение статьи (сохраняется в кэш Redis)
        mockMvc.perform(get("/api/v1/articles/{id}", articleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("Иван Петров"));

        // 3. Обновление статьи (должно обновить БД и сбросить кэш в Redis)
        ArticleRequest updateRequest = new ArticleRequest(
                "Запуск Spring Boot в Docker — обновлено",
                "Обновлённый текст статьи.",
                "Иван Петров",
                LocalDateTime.of(2026, 12, 20, 14, 30)
        );

        mockMvc.perform(put("/api/v1/articles/{id}", articleId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Запуск Spring Boot в Docker — обновлено"));

        // 4. Повторное чтение должно вернуть обновлённый заголовок, а не устаревший кэш
        mockMvc.perform(get("/api/v1/articles/{id}", articleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Запуск Spring Boot в Docker — обновлено"));

        // 5. Удаление статьи
        mockMvc.perform(delete("/api/v1/articles/{id}", articleId))
                .andExpect(status().isNoContent());

        // 6. Попытка получить удалённую статью -> 404 Not Found
        mockMvc.perform(get("/api/v1/articles/{id}", articleId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void videoAndPodcastWithEpisodes_shouldPersistAndValidateDuplicates() throws Exception {
        // 1. Создание видео
        VideoRequest videoRequest = new VideoRequest(
                "Введение в PostgreSQL",
                "https://cdn.example.com/postgres.mp4",
                1200
        );

        MvcResult videoResult = mockMvc.perform(post("/api/v1/videos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(videoRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.durationSeconds").value(1200))
                .andReturn();

        Long videoId = extractId(videoResult);

        mockMvc.perform(get("/api/v1/videos/{id}", videoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Введение в PostgreSQL"));

        // 2. Создание подкаста сразу с первым эпизодом
        PodcastEpisodeRequest firstEpisode = new PodcastEpisodeRequest(
                1, "Эпизод 1: Старт", "https://cdn.example.com/ep1.mp3", 1800);
        PodcastRequest podcastRequest = new PodcastRequest("Бэкенд-подкаст", List.of(firstEpisode));

        MvcResult podcastResult = mockMvc.perform(post("/api/v1/podcasts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(podcastRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.episodes", hasSize(1)))
                .andReturn();

        Long podcastId = extractId(podcastResult);

        // 3. Добавление второго эпизода
        PodcastEpisodeRequest secondEpisode = new PodcastEpisodeRequest(
                2, "Эпизод 2: Redis", "https://cdn.example.com/ep2.mp3", 2100);

        mockMvc.perform(post("/api/v1/podcasts/{podcastId}/episodes", podcastId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(secondEpisode)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.episodeNumber").value(2));

        // 4. Попытка добавить эпизод с уже занятым номером -> 409 Conflict
        mockMvc.perform(post("/api/v1/podcasts/{podcastId}/episodes", podcastId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(secondEpisode)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // 5. Проверка, что у подкаста оба эпизода
        mockMvc.perform(get("/api/v1/podcasts/{id}", podcastId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.episodes", hasSize(2)));
    }

    @Test
    void validationErrorsAndNotFound_shouldReturnUnifiedErrorResponse() throws Exception {
        // Пустой заголовок, некорректный URL и отрицательная длительность -> 400 Bad Request
        VideoRequest invalidVideo = new VideoRequest("", "invalid-url", -10);

        mockMvc.perform(post("/api/v1/videos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidVideo)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.title").exists())
                .andExpect(jsonPath("$.fieldErrors.url").exists())
                .andExpect(jsonPath("$.fieldErrors.durationSeconds").exists());

        // Запрос несуществующего подкаста -> 404 Not Found
        mockMvc.perform(get("/api/v1/podcasts/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void popularityRanking_shouldSortContentByViewsInRedis() throws Exception {
        ArticleRequest articleRequest = new ArticleRequest(
                "Статья о Redis",
                "Текст про Sorted Sets.",
                "Мария",
                LocalDateTime.of(2026, 12, 19, 10, 0)
        );
        Long articleId = extractId(mockMvc.perform(post("/api/v1/articles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(articleRequest)))
                .andExpect(status().isCreated())
                .andReturn());

        VideoRequest videoRequest = new VideoRequest(
                "Видео о кэшировании",
                "https://cdn.example.com/cache.mp4",
                720
        );
        Long videoId = extractId(mockMvc.perform(post("/api/v1/videos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(videoRequest)))
                .andExpect(status().isCreated())
                .andReturn());

        // Видео просмотрели 3 раза, статью — 1 раз
        mockMvc.perform(get("/api/v1/videos/{id}", videoId)).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/videos/{id}", videoId)).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/videos/{id}", videoId)).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/articles/{id}", articleId)).andExpect(status().isOk());

        // Проверяем рейтинг популярного контента
        mockMvc.perform(get("/api/v1/popular").param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].contentType").value("VIDEO"))
                .andExpect(jsonPath("$[0].contentId").value(videoId))
                .andExpect(jsonPath("$[0].views").value(3))
                .andExpect(jsonPath("$[1].contentType").value("ARTICLE"))
                .andExpect(jsonPath("$[1].contentId").value(articleId))
                .andExpect(jsonPath("$[1].views").value(1));

        // После удаления видео оно должно исчезнуть из рейтинга
        mockMvc.perform(delete("/api/v1/videos/{id}", videoId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/popular").param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].contentType").value("ARTICLE"));
    }

    private Long extractId(MvcResult result) throws Exception {
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.get("id").asLong();
    }
}