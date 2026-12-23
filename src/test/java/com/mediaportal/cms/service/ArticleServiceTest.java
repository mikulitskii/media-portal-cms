package com.mediaportal.cms.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mediaportal.cms.dto.ArticleRequest;
import com.mediaportal.cms.dto.ArticleResponse;
import com.mediaportal.cms.entity.Article;
import com.mediaportal.cms.exception.ResourceNotFoundException;
import com.mediaportal.cms.mapper.ContentMapper;
import com.mediaportal.cms.repository.ArticleRepository;

/**
 * Модульные тесты для бизнес-логики ArticleService.
 */
@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    @Mock
    private ArticleRepository articleRepository;

    private ArticleService articleService;

    @BeforeEach
    void setUp() {
        articleService = new ArticleService(articleRepository, new ContentMapper());
    }

    @Test
    void create_shouldSaveAndReturnArticle() {
        LocalDateTime publishedAt = LocalDateTime.of(2026, 12, 19, 12, 0);
        ArticleRequest request = new ArticleRequest(
                "Spring Boot на практике",
                "Подробный разбор создания REST API.",
                "Иван Петров",
                publishedAt
        );

        Article saved = new Article(
                request.getTitle(),
                request.getContent(),
                request.getAuthor(),
                request.getPublishedAt()
        );
        saved.setId(1L);

        when(articleRepository.save(any(Article.class))).thenReturn(saved);

        ArticleResponse response = articleService.create(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Spring Boot на практике", response.getTitle());
        assertEquals("Иван Петров", response.getAuthor());
        verify(articleRepository).save(any(Article.class));
    }

    @Test
    void findAll_shouldReturnListOfArticles() {
        Article article = new Article("Заголовок", "Текст", "Автор", LocalDateTime.of(2026, 12, 1, 10, 0));
        article.setId(1L);

        when(articleRepository.findAllByOrderByPublishedAtDesc()).thenReturn(List.of(article));

        List<ArticleResponse> result = articleService.findAll();

        assertEquals(1, result.size());
        assertEquals("Заголовок", result.get(0).getTitle());
    }

    @Test
    void findById_whenExists_shouldReturnArticle() {
        Article article = new Article("Новость", "Текст новости", "Анна", LocalDateTime.of(2026, 12, 5, 9, 30));
        article.setId(10L);

        when(articleRepository.findById(10L)).thenReturn(Optional.of(article));

        ArticleResponse response = articleService.findById(10L);

        assertEquals(10L, response.getId());
        assertEquals("Новость", response.getTitle());
    }

    @Test
    void findById_whenNotFound_shouldThrowException() {
        when(articleRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> articleService.findById(999L));
    }

    @Test
    void update_whenExists_shouldUpdateFieldsAndSave() {
        LocalDateTime oldDate = LocalDateTime.of(2026, 12, 1, 10, 0);
        LocalDateTime newDate = LocalDateTime.of(2026, 12, 20, 15, 0);

        Article existing = new Article("Старый заголовок", "Старый текст", "Старый автор", oldDate);
        existing.setId(5L);

        ArticleRequest request = new ArticleRequest("Новый заголовок", "Новый текст", "Новый автор", newDate);

        when(articleRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(articleRepository.save(existing)).thenReturn(existing);

        ArticleResponse updated = articleService.update(5L, request);

        assertEquals(5L, updated.getId());
        assertEquals("Новый заголовок", updated.getTitle());
        assertEquals("Новый текст", updated.getContent());
        assertEquals("Новый автор", updated.getAuthor());
        assertEquals(newDate, updated.getPublishedAt());
        verify(articleRepository).save(existing);
    }

    @Test
    void update_whenNotFound_shouldThrowException() {
        ArticleRequest request = new ArticleRequest("Заголовок", "Текст", "Автор", LocalDateTime.now());
        when(articleRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> articleService.update(404L, request));
        verify(articleRepository, never()).save(any());
    }

    @Test
    void delete_whenExists_shouldDeleteArticle() {
        when(articleRepository.existsById(3L)).thenReturn(true);

        articleService.delete(3L);

        verify(articleRepository).deleteById(3L);
    }

    @Test
    void delete_whenNotFound_shouldThrowException() {
        when(articleRepository.existsById(3L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> articleService.delete(3L));
        verify(articleRepository, never()).deleteById(any());
    }
}