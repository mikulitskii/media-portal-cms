package com.mediaportal.cms.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mediaportal.cms.config.RedisConfig;
import com.mediaportal.cms.dto.PodcastEpisodeRequest;
import com.mediaportal.cms.dto.PodcastEpisodeResponse;
import com.mediaportal.cms.dto.PodcastRequest;
import com.mediaportal.cms.dto.PodcastResponse;
import com.mediaportal.cms.entity.Podcast;
import com.mediaportal.cms.entity.PodcastEpisode;
import com.mediaportal.cms.exception.DuplicateResourceException;
import com.mediaportal.cms.exception.ResourceNotFoundException;
import com.mediaportal.cms.mapper.ContentMapper;
import com.mediaportal.cms.repository.PodcastEpisodeRepository;
import com.mediaportal.cms.repository.PodcastRepository;

/**
 * Сервис для управления подкастами и их эпизодами с кэшированием в Redis.
 */
@Service
public class PodcastService {

    private final PodcastRepository podcastRepository;
    private final PodcastEpisodeRepository episodeRepository;
    private final ContentMapper contentMapper;

    public PodcastService(
            PodcastRepository podcastRepository,
            PodcastEpisodeRepository episodeRepository,
            ContentMapper contentMapper) {
        this.podcastRepository = podcastRepository;
        this.episodeRepository = episodeRepository;
        this.contentMapper = contentMapper;
    }

    @Transactional(readOnly = true)
    public List<PodcastResponse> findAll() {
        List<Podcast> podcasts = podcastRepository.findAllByOrderByIdDesc();
        List<PodcastResponse> responses = new ArrayList<>();
        for (Podcast podcast : podcasts) {
            responses.add(contentMapper.toPodcastResponse(podcast));
        }
        return responses;
    }

    @Transactional(readOnly = true)
    @Cacheable(value = RedisConfig.PODCASTS_CACHE, key = "#id")
    public PodcastResponse findById(Long id) {
        Podcast podcast = podcastRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Подкаст с id=" + id + " не найден"));
        return contentMapper.toPodcastResponse(podcast);
    }

    @Transactional
    public PodcastResponse create(PodcastRequest request) {
        Podcast podcast = new Podcast(request.getTitle());

        if (request.getEpisodes() != null && !request.getEpisodes().isEmpty()) {
            validateUniqueEpisodeNumbers(request.getEpisodes());
            for (PodcastEpisodeRequest episodeRequest : request.getEpisodes()) {
                PodcastEpisode episode = new PodcastEpisode(
                        episodeRequest.getEpisodeNumber(),
                        episodeRequest.getTitle(),
                        episodeRequest.getAudioUrl(),
                        episodeRequest.getDurationSeconds()
                );
                podcast.addEpisode(episode);
            }
        }

        Podcast saved = podcastRepository.save(podcast);
        return contentMapper.toPodcastResponse(saved);
    }

    @Transactional
    @CacheEvict(value = RedisConfig.PODCASTS_CACHE, key = "#id")
    public PodcastResponse update(Long id, PodcastRequest request) {
        Podcast podcast = podcastRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Подкаст с id=" + id + " не найден"));

        podcast.setTitle(request.getTitle());

        // Заменяем список эпизодов только если он передан и не пуст, чтобы случайным PUT не удалить старые выпуски
        if (request.getEpisodes() != null && !request.getEpisodes().isEmpty()) {
            validateUniqueEpisodeNumbers(request.getEpisodes());
            podcast.getEpisodes().clear();
            // Сбрасываем DELETE в БД до INSERT новых записей, чтобы не сработало уникальное ограничение
            podcastRepository.flush();

            for (PodcastEpisodeRequest episodeRequest : request.getEpisodes()) {
                PodcastEpisode episode = new PodcastEpisode(
                        episodeRequest.getEpisodeNumber(),
                        episodeRequest.getTitle(),
                        episodeRequest.getAudioUrl(),
                        episodeRequest.getDurationSeconds()
                );
                podcast.addEpisode(episode);
            }
        }

        Podcast updated = podcastRepository.save(podcast);
        return contentMapper.toPodcastResponse(updated);
    }

    @Transactional
    @CacheEvict(value = RedisConfig.PODCASTS_CACHE, key = "#id")
    public void delete(Long id) {
        if (!podcastRepository.existsById(id)) {
            throw new ResourceNotFoundException("Подкаст с id=" + id + " не найден");
        }
        podcastRepository.deleteById(id);
    }

    @Transactional
    @CacheEvict(value = RedisConfig.PODCASTS_CACHE, key = "#podcastId")
    public PodcastEpisodeResponse addEpisode(Long podcastId, PodcastEpisodeRequest request) {
        Podcast podcast = podcastRepository.findById(podcastId)
                .orElseThrow(() -> new ResourceNotFoundException("Подкаст с id=" + podcastId + " не найден"));

        if (episodeRepository.existsByPodcastIdAndEpisodeNumber(podcastId, request.getEpisodeNumber())) {
            throw new DuplicateResourceException(
                    "Эпизод с номером " + request.getEpisodeNumber() + " уже существует в этом подкасте");
        }

        PodcastEpisode episode = new PodcastEpisode(
                request.getEpisodeNumber(),
                request.getTitle(),
                request.getAudioUrl(),
                request.getDurationSeconds()
        );
        episode.setPodcast(podcast);

        PodcastEpisode saved = episodeRepository.save(episode);
        return contentMapper.toEpisodeResponse(saved);
    }

    @Transactional
    @CacheEvict(value = RedisConfig.PODCASTS_CACHE, key = "#podcastId")
    public PodcastEpisodeResponse updateEpisode(Long podcastId, Long episodeId, PodcastEpisodeRequest request) {
        PodcastEpisode episode = episodeRepository.findByIdAndPodcastId(episodeId, podcastId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Эпизод с id=" + episodeId + " не найден в подкасте id=" + podcastId));

        boolean numberChanged = !episode.getEpisodeNumber().equals(request.getEpisodeNumber());
        if (numberChanged && episodeRepository.existsByPodcastIdAndEpisodeNumber(podcastId, request.getEpisodeNumber())) {
            throw new DuplicateResourceException(
                    "Эпизод с номером " + request.getEpisodeNumber() + " уже существует в этом подкасте");
        }

        episode.setEpisodeNumber(request.getEpisodeNumber());
        episode.setTitle(request.getTitle());
        episode.setAudioUrl(request.getAudioUrl());
        episode.setDurationSeconds(request.getDurationSeconds());

        PodcastEpisode updated = episodeRepository.save(episode);
        return contentMapper.toEpisodeResponse(updated);
    }

    @Transactional
    @CacheEvict(value = RedisConfig.PODCASTS_CACHE, key = "#podcastId")
    public void deleteEpisode(Long podcastId, Long episodeId) {
        PodcastEpisode episode = episodeRepository.findByIdAndPodcastId(episodeId, podcastId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Эпизод с id=" + episodeId + " не найден в подкасте id=" + podcastId));
        episodeRepository.delete(episode);
    }

    /**
     * Проверяет, что в переданном списке эпизодов нет повторяющихся номеров.
     */
    private void validateUniqueEpisodeNumbers(List<PodcastEpisodeRequest> episodes) {
        Set<Integer> seenNumbers = new HashSet<>();
        for (PodcastEpisodeRequest episode : episodes) {
            if (!seenNumbers.add(episode.getEpisodeNumber())) {
                throw new DuplicateResourceException(
                        "В запросе повторяется номер эпизода: " + episode.getEpisodeNumber());
            }
        }
    }
}