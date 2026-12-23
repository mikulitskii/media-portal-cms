package com.mediaportal.cms.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Входные данные для создания или обновления статьи.
 */
@Schema(description = "Запрос на создание или обновление статьи")
public class ArticleRequest {

    @NotBlank(message = "Заголовок статьи обязателен")
    @Size(max = 255, message = "Заголовок не должен превышать 255 символов")
    @Schema(description = "Заголовок статьи", example = "Введение в Spring Boot")
    private String title;

    @NotBlank(message = "Текст статьи обязателен")
    @Schema(description = "Полный текст статьи", example = "Spring Boot упрощает создание веб-приложений на Java...")
    private String content;

    @NotBlank(message = "Автор статьи обязателен")
    @Size(max = 150, message = "Имя автора не должно превышать 150 символов")
    @Schema(description = "Имя автора", example = "Иван Петров")
    private String author;

    @NotNull(message = "Дата публикации обязательна")
    @Schema(description = "Дата и время публикации", example = "2026-12-19T12:00:00")
    private LocalDateTime publishedAt;

    public ArticleRequest() {
    }

    public ArticleRequest(String title, String content, String author, LocalDateTime publishedAt) {
        this.title = title;
        this.content = content;
        this.author = author;
        this.publishedAt = publishedAt;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }
}