package com.mediaportal.cms.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Выходные данные подкаста вместе со списком его эпизодов.
 */
@Schema(description = "Данные подкаста")
public class PodcastResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "Идентификатор подкаста", example = "1")
    private Long id;

    @Schema(description = "Заголовок подкаста", example = "Java-разработка на практике")
    private String title;

    @Schema(description = "Список эпизодов подкаста")
    private List<PodcastEpisodeResponse> episodes = new ArrayList<>();

    public PodcastResponse() {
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

    public List<PodcastEpisodeResponse> getEpisodes() {
        return episodes;
    }

    public void setEpisodes(List<PodcastEpisodeResponse> episodes) {
        this.episodes = episodes;
    }
}