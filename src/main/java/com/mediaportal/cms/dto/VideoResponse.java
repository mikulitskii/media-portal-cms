package com.mediaportal.cms.dto;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Выходные данные видео. Реализует Serializable для хранения в Redis-кэше.
 */
@Schema(description = "Данные видео")
public class VideoResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "Идентификатор видео", example = "1")
    private Long id;

    @Schema(description = "Заголовок видео", example = "Docker Compose за 15 минут")
    private String title;

    @Schema(description = "Ссылка на видео")
    private String url;

    @Schema(description = "Длительность в секундах", example = "900")
    private Integer durationSeconds;

    public VideoResponse() {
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

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }
}