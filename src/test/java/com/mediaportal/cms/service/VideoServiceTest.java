package com.mediaportal.cms.service;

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

import com.mediaportal.cms.dto.VideoRequest;
import com.mediaportal.cms.dto.VideoResponse;
import com.mediaportal.cms.entity.Video;
import com.mediaportal.cms.exception.ResourceNotFoundException;
import com.mediaportal.cms.mapper.ContentMapper;
import com.mediaportal.cms.repository.VideoRepository;

/**
 * Модульные тесты для бизнес-логики VideoService.
 */
@ExtendWith(MockitoExtension.class)
class VideoServiceTest {

    @Mock
    private VideoRepository videoRepository;

    private VideoService videoService;

    @BeforeEach
    void setUp() {
        videoService = new VideoService(videoRepository, new ContentMapper());
    }

    @Test
    void create_shouldSaveAndReturnVideo() {
        VideoRequest request = new VideoRequest(
                "Docker за 15 минут",
                "https://cdn.example.com/docker.mp4",
                900
        );

        Video saved = new Video(request.getTitle(), request.getUrl(), request.getDurationSeconds());
        saved.setId(1L);

        when(videoRepository.save(any(Video.class))).thenReturn(saved);

        VideoResponse response = videoService.create(request);

        assertEquals(1L, response.getId());
        assertEquals("Docker за 15 минут", response.getTitle());
        assertEquals(900, response.getDurationSeconds());
        verify(videoRepository).save(any(Video.class));
    }

    @Test
    void findById_whenNotFound_shouldThrowException() {
        when(videoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> videoService.findById(99L));
    }

    @Test
    void update_whenExists_shouldUpdateFields() {
        Video existing = new Video("Старое видео", "https://cdn.example.com/old.mp4", 300);
        existing.setId(2L);

        VideoRequest request = new VideoRequest("Новое видео", "https://cdn.example.com/new.mp4", 600);

        when(videoRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(videoRepository.save(existing)).thenReturn(existing);

        VideoResponse response = videoService.update(2L, request);

        assertEquals("Новое видео", response.getTitle());
        assertEquals("https://cdn.example.com/new.mp4", response.getUrl());
        assertEquals(600, response.getDurationSeconds());
    }

    @Test
    void delete_whenExists_shouldDeleteVideo() {
        when(videoRepository.existsById(7L)).thenReturn(true);

        videoService.delete(7L);

        verify(videoRepository).deleteById(7L);
    }

    @Test
    void delete_whenNotFound_shouldThrowException() {
        when(videoRepository.existsById(7L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> videoService.delete(7L));
        verify(videoRepository, never()).deleteById(any());
    }
}