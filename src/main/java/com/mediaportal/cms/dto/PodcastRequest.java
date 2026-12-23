package com.mediaportal.cms.dto;

import java.util.ArrayList;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Входные данные для создания или обновления подкаста.
 * Поле episodes необязательно: при создании можно передать сразу список эпизодов.
 */
@Schema(description = "Запрос на создание или обновление подкаста")
public class PodcastRequest {

    @NotBlank(message = "Заголовок подкаста обязателен")
    @Size(max = 255, message = "Заголовок не должен превышать 255 символов")
    @Schema(description = "Заголовок подкаста", example = "Java-разработка на практике")
    private String title;

    @Valid
    @Schema(description = "Список эпизодов подкаста (необязательно)")
    private List<PodcastEpisodeRequest> episodes = new ArrayList<>();

    public PodcastRequest() {
    }

    public PodcastRequest(String title, List<PodcastEpisodeRequest> episodes) {
        this.title = title;
        this.episodes = episodes;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<PodcastEpisodeRequest> getEpisodes() {
        return episodes;
    }

    public void setEpisodes(List<PodcastEpisodeRequest> episodes) {
        this.episodes = episodes;
    }
}