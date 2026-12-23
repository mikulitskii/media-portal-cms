package com.mediaportal.cms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mediaportal.cms.entity.Video;

/**
 * Репозиторий для работы с видео в PostgreSQL.
 */
public interface VideoRepository extends JpaRepository<Video, Long> {

    List<Video> findAllByOrderByIdDesc();
}