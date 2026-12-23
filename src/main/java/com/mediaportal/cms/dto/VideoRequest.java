package com.mediaportal.cms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Входные данные для создания или обновления видео.
 */
@Schema(description = "Запрос на создание или обновление видео")
public class VideoRequest {

    @NotBlank(message = "Заголовок видео обязателен")
    @Size(max = 255, message = "Заголовок не должен превышать 255 символов")
    @Schema(description = "Заголовок видео", example = "Docker Compose за 15 минут")
    private String title;

    @NotBlank(message = "URL видео обязателен")
    @Size(max = 2048, message = "URL не должен превышать 2048 символов")
    @Pattern(regexp = "^https?://.+", message = "URL должен начинаться с http:// или https://")
    @Schema(description = "Ссылка на видео", example = "https://cdn.mediaportal.example/videos/docker-compose.mp4")
    private String url;

    @NotNull(message = "Длительность видео обязательна")
    @Positive(message = "Длительность должна быть больше 0 секунд")
    @Schema(description = "Длительность в секундах", example = "900")
    private Integer durationSeconds;

    public VideoRequest() {
    }

    public VideoRequest(String title, String url, Integer durationSeconds) {
        this.title = title;
        this.url = url;
        this.durationSeconds = durationSeconds;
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