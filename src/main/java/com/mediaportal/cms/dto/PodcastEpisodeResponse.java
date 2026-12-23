package com.mediaportal.cms.dto;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Выходные данные эпизода подкаста.
 */
@Schema(description = "Данные эпизода подкаста")
public class PodcastEpisodeResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "Идентификатор эпизода", example = "1")
    private Long id;

    @Schema(description = "Номер эпизода", example = "1")
    private Integer episodeNumber;

    @Schema(description = "Заголовок эпизода", example = "Зачем нужны миграции Flyway")
    private String title;

    @Schema(description = "URL аудиофайла")
    private String audioUrl;

    @Schema(description = "Длительность в секундах", example = "1800")
    private Integer durationSeconds;

    public PodcastEpisodeResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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