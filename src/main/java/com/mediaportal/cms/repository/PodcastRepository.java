package com.mediaportal.cms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.mediaportal.cms.entity.Podcast;

/**
 * Репозиторий для работы с подкастами.
 * EntityGraph позволяет сразу загружать список эпизодов одним запросом.
 */
public interface PodcastRepository extends JpaRepository<Podcast, Long> {

    @EntityGraph(attributePaths = "episodes")
    List<Podcast> findAllByOrderByIdDesc();

    @Override
    @EntityGraph(attributePaths = "episodes")
    Optional<Podcast> findById(Long id);
}