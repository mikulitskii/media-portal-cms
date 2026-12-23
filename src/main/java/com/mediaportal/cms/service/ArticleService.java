package com.mediaportal.cms.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mediaportal.cms.config.RedisConfig;
import com.mediaportal.cms.dto.ArticleRequest;
import com.mediaportal.cms.dto.ArticleResponse;
import com.mediaportal.cms.entity.Article;
import com.mediaportal.cms.exception.ResourceNotFoundException;
import com.mediaportal.cms.mapper.ContentMapper;
import com.mediaportal.cms.repository.ArticleRepository;

/**
 * Сервис для CRUD-операций над статьями с кэшированием отдельных записей в Redis.
 */
@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final ContentMapper contentMapper;

    public ArticleService(ArticleRepository articleRepository, ContentMapper contentMapper) {
        this.articleRepository = articleRepository;
        this.contentMapper = contentMapper;
    }

    @Transactional(readOnly = true)
    public List<ArticleResponse> findAll() {
        List<Article> articles = articleRepository.findAllByOrderByPublishedAtDesc();
        List<ArticleResponse> responses = new ArrayList<>();
        for (Article article : articles) {
            responses.add(contentMapper.toArticleResponse(article));
        }
        return responses;
    }

    @Transactional(readOnly = true)
    @Cacheable(value = RedisConfig.ARTICLES_CACHE, key = "#id")
    public ArticleResponse findById(Long id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Статья с id=" + id + " не найдена"));
        return contentMapper.toArticleResponse(article);
    }

    @Transactional
    public ArticleResponse create(ArticleRequest request) {
        Article article = new Article(
                request.getTitle(),
                request.getContent(),
                request.getAuthor(),
                request.getPublishedAt()
        );
        Article saved = articleRepository.save(article);
        return contentMapper.toArticleResponse(saved);
    }

    @Transactional
    @CacheEvict(value = RedisConfig.ARTICLES_CACHE, key = "#id")
    public ArticleResponse update(Long id, ArticleRequest request) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Статья с id=" + id + " не найдена"));

        article.setTitle(request.getTitle());
        article.setContent(request.getContent());
        article.setAuthor(request.getAuthor());
        article.setPublishedAt(request.getPublishedAt());

        Article updated = articleRepository.save(article);
        return contentMapper.toArticleResponse(updated);
    }

    @Transactional
    @CacheEvict(value = RedisConfig.ARTICLES_CACHE, key = "#id")
    public void delete(Long id) {
        if (!articleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Статья с id=" + id + " не найдена");
        }
        articleRepository.deleteById(id);
    }
}