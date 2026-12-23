package com.mediaportal.cms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Входные данные для создания или обновления эпизода подкаста.
 */
@Schema(description = "Запрос на создание или обновление эпизода подкаста")
public class PodcastEpisodeRequest {

    @NotNull(message = "Номер эпизода обязателен")
    @Positive(message = "Номер эпизода должен быть больше 0")
    @Schema(description = "Порядковый номер эпизода", example = "1")
    private Integer episodeNumber;

    @NotBlank(message = "Заголовок эпизода обязателен")
    @Size(max = 255, message = "Заголовок не должен превышать 255 символов")
    @Schema(description = "Заголовок эпизода", example = "Зачем нужны миграции Flyway")
    private String title;

    @NotBlank(message = "URL аудиофайла обязателен")
    @Size(max = 2048, message = "URL аудиофайла не должен превышать 2048 символов")
    @Pattern(regexp = "^https?://.+", message = "URL аудиофайла должен начинаться с http:// или https://")
    @Schema(description = "Ссылка на аудиофайл", example = "https://cdn.mediaportal.example/audio/ep1.mp3")
    private String audioUrl;

    @NotNull(message = "Длительность эпизода обязательна")
    @Positive(message = "Длительность должна быть больше 0 секунд")
    @Schema(description = "Длительность в секундах", example = "1800")
    private Integer durationSeconds;

    public PodcastEpisodeRequest() {
    }

    public PodcastEpisodeRequest(Integer episodeNumber, String title, String audioUrl, Integer durationSeconds) {
        this.episodeNumber = episodeNumber;
        this.title = title;
        this.audioUrl = audioUrl;
        this.durationSeconds = durationSeconds;
    }

    public Integer getEpisodeNumber() {
        return episodeNumber;
    }

    public void setEpisodeNumber(Integer episodeNumber) {
        this.episodeNumber = episodeNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public void setAudioUrl(String audioUrl) {
        this.audioUrl = audioUrl;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }
}