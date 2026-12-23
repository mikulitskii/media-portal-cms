package com.mediaportal.cms.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mediaportal.cms.config.RedisConfig;
import com.mediaportal.cms.dto.VideoRequest;
import com.mediaportal.cms.dto.VideoResponse;
import com.mediaportal.cms.entity.Video;
import com.mediaportal.cms.exception.ResourceNotFoundException;
import com.mediaportal.cms.mapper.ContentMapper;
import com.mediaportal.cms.repository.VideoRepository;

/**
 * Сервис для CRUD-операций над видео с кэшированием отдельных записей в Redis.
 */
@Service
public class VideoService {

    private final VideoRepository videoRepository;
    private final ContentMapper contentMapper;

    public VideoService(VideoRepository videoRepository, ContentMapper contentMapper) {
        this.videoRepository = videoRepository;
        this.contentMapper = contentMapper;
    }

    @Transactional(readOnly = true)
    public List<VideoResponse> findAll() {
        List<Video> videos = videoRepository.findAllByOrderByIdDesc();
        List<VideoResponse> responses = new ArrayList<>();
        for (Video video : videos) {
            responses.add(contentMapper.toVideoResponse(video));
        }
        return responses;
    }

    @Transactional(readOnly = true)
    @Cacheable(value = RedisConfig.VIDEOS_CACHE, key = "#id")
    public VideoResponse findById(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Видео с id=" + id + " не найдено"));
        return contentMapper.toVideoResponse(video);
    }

    @Transactional
    public VideoResponse create(VideoRequest request) {
        Video video = new Video(
                request.getTitle(),
                request.getUrl(),
                request.getDurationSeconds()
        );
        Video saved = videoRepository.save(video);
        return contentMapper.toVideoResponse(saved);
    }

    @Transactional
    @CacheEvict(value = RedisConfig.VIDEOS_CACHE, key = "#id")
    public VideoResponse update(Long id, VideoRequest request) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Видео с id=" + id + " не найдено"));

        video.setTitle(request.getTitle());
        video.setUrl(request.getUrl());
        video.setDurationSeconds(request.getDurationSeconds());

        Video updated = videoRepository.save(video);
        return contentMapper.toVideoResponse(updated);
    }

    @Transactional
    @CacheEvict(value = RedisConfig.VIDEOS_CACHE, key = "#id")
    public void delete(Long id) {
        if (!videoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Видео с id=" + id + " не найдено");
        }
        videoRepository.deleteById(id);
    }
}