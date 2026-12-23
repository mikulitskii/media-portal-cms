package com.mediaportal.cms.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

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
 * Модульные тесты для бизнес-логики PodcastService (подкасты и их эпизоды).
 */
@ExtendWith(MockitoExtension.class)
class PodcastServiceTest {

    @Mock
    private PodcastRepository podcastRepository;

    @Mock
    private PodcastEpisodeRepository episodeRepository;

    private PodcastService podcastService;

    @BeforeEach
    void setUp() {
        podcastService = new PodcastService(podcastRepository, episodeRepository, new ContentMapper());
    }

    @Test
    void create_withEpisodes_shouldSavePodcastAndEpisodes() {
        PodcastEpisodeRequest ep1 = new PodcastEpisodeRequest(
                1, "Пилотный выпуск", "https://cdn.example.com/ep1.mp3", 1200);
        PodcastRequest request = new PodcastRequest("Подкаст о Java", List.of(ep1));

        when(podcastRepository.save(any(Podcast.class))).thenAnswer(invocation -> {
            Podcast podcast = invocation.getArgument(0);
            podcast.setId(1L);
            podcast.getEpisodes().get(0).setId(10L);
            return podcast;
        });

        PodcastResponse response = podcastService.create(request);

        assertEquals(1L, response.getId());
        assertEquals("Подкаст о Java", response.getTitle());
        assertEquals(1, response.getEpisodes().size());
        assertEquals("Пилотный выпуск", response.getEpisodes().get(0).getTitle());
    }

    @Test
    void create_withDuplicateEpisodeNumbers_shouldThrowDuplicateException() {
        PodcastEpisodeRequest ep1 = new PodcastEpisodeRequest(
                1, "Выпуск 1", "https://cdn.example.com/ep1.mp3", 1000);
        PodcastEpisodeRequest ep2 = new PodcastEpisodeRequest(
                1, "Выпуск 1 дубликат", "https://cdn.example.com/ep1-dup.mp3", 1100);
        PodcastRequest request = new PodcastRequest("Подкаст", List.of(ep1, ep2));

        assertThrows(DuplicateResourceException.class, () -> podcastService.create(request));
        verify(podcastRepository, never()).save(any());
    }

    @Test
    void addEpisode_whenValid_shouldSaveEpisode() {
        Podcast podcast = new Podcast("Подкаст о Spring");
        podcast.setId(5L);

        PodcastEpisodeRequest request = new PodcastEpisodeRequest(
                2, "Выпуск про Flyway", "https://cdn.example.com/ep2.mp3", 1500);

        when(podcastRepository.findById(5L)).thenReturn(Optional.of(podcast));
        when(episodeRepository.existsByPodcastIdAndEpisodeNumber(5L, 2)).thenReturn(false);
        when(episodeRepository.save(any(PodcastEpisode.class))).thenAnswer(invocation -> {
            PodcastEpisode ep = invocation.getArgument(0);
            ep.setId(20L);
            return ep;
        });

        PodcastEpisodeResponse response = podcastService.addEpisode(5L, request);

        assertEquals(20L, response.getId());
        assertEquals(2, response.getEpisodeNumber());
        assertEquals("Выпуск про Flyway", response.getTitle());
    }

    @Test
    void addEpisode_whenDuplicateNumber_shouldThrowDuplicateException() {
        Podcast podcast = new Podcast("Подкаст о Spring");
        podcast.setId(5L);

        PodcastEpisodeRequest request = new PodcastEpisodeRequest(
                1, "Выпуск 1", "https://cdn.example.com/ep1.mp3", 1500);

        when(podcastRepository.findById(5L)).thenReturn(Optional.of(podcast));
        when(episodeRepository.existsByPodcastIdAndEpisodeNumber(5L, 1)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> podcastService.addEpisode(5L, request));
        verify(episodeRepository, never()).save(any());
    }

    @Test
    void deleteEpisode_whenNotFound_shouldThrowNotFoundException() {
        when(episodeRepository.findByIdAndPodcastId(99L, 5L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> podcastService.deleteEpisode(5L, 99L));
    }
}