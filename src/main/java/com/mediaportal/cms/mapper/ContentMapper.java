package com.mediaportal.cms.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.mediaportal.cms.dto.ArticleResponse;
import com.mediaportal.cms.dto.PodcastEpisodeResponse;
import com.mediaportal.cms.dto.PodcastResponse;
import com.mediaportal.cms.dto.VideoResponse;
import com.mediaportal.cms.entity.Article;
import com.mediaportal.cms.entity.Podcast;
import com.mediaportal.cms.entity.PodcastEpisode;
import com.mediaportal.cms.entity.Video;

/**
 * Простой маппер для преобразования JPA-сущностей в DTO-ответы.
 */
@Component
public class ContentMapper {

    public ArticleResponse toArticleResponse(Article article) {
        ArticleResponse dto = new ArticleResponse();
        dto.setId(article.getId());
        dto.setTitle(article.getTitle());
        dto.setContent(article.getContent());
        dto.setAuthor(article.getAuthor());
        dto.setPublishedAt(article.getPublishedAt());
        return dto;
    }

    public VideoResponse toVideoResponse(Video video) {
        VideoResponse dto = new VideoResponse();
        dto.setId(video.getId());
        dto.setTitle(video.getTitle());
        dto.setUrl(video.getUrl());
        dto.setDurationSeconds(video.getDurationSeconds());
        return dto;
    }

    public PodcastEpisodeResponse toEpisodeResponse(PodcastEpisode episode) {
        PodcastEpisodeResponse dto = new PodcastEpisodeResponse();
        dto.setId(episode.getId());
        dto.setEpisodeNumber(episode.getEpisodeNumber());
        dto.setTitle(episode.getTitle());
        dto.setAudioUrl(episode.getAudioUrl());
        dto.setDurationSeconds(episode.getDurationSeconds());
        return dto;
    }

    public PodcastResponse toPodcastResponse(Podcast podcast) {
        PodcastResponse dto = new PodcastResponse();
        dto.setId(podcast.getId());
        dto.setTitle(podcast.getTitle());

        List<PodcastEpisodeResponse> episodeDtos = new ArrayList<>();
        if (podcast.getEpisodes() != null) {
            for (PodcastEpisode episode : podcast.getEpisodes()) {
                episodeDtos.add(toEpisodeResponse(episode));
            }
        }
        dto.setEpisodes(episodeDtos);
        return dto;
    }
}