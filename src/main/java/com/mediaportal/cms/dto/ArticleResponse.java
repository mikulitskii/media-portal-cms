package com.mediaportal.cms.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Выходные данные статьи. Реализует Serializable для хранения в Redis-кэше.
 */
@Schema(description = "Данные статьи")
public class ArticleResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "Идентификатор статьи", example = "1")
    private Long id;

    @Schema(description = "Заголовок статьи", example = "Введение в Spring Boot")
    private String title;

    @Schema(description = "Текст статьи")
    private String content;

    @Schema(description = "Автор статьи", example = "Иван Петров")
    private String author;

    @Schema(description = "Дата публикации", example = "2026-12-19T12:00:00")
    private LocalDateTime publishedAt;

    public ArticleResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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