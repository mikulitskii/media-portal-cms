package com.mediaportal.cms.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mediaportal.cms.entity.PodcastEpisode;

/**
 * Репозиторий для работы с эпизодами подкастов.
 */
public interface PodcastEpisodeRepository extends JpaRepository<PodcastEpisode, Long> {

    Optional<PodcastEpisode> findByIdAndPodcastId(Long id, Long podcastId);

    boolean existsByPodcastIdAndEpisodeNumber(Long podcastId, Integer episodeNumber);
}