package com.mediaportal.cms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mediaportal.cms.entity.Article;

/**
 * Репозиторий для работы со статьями в PostgreSQL.
 */
public interface ArticleRepository extends JpaRepository<Article, Long> {

    List<Article> findAllByOrderByPublishedAtDesc();
}