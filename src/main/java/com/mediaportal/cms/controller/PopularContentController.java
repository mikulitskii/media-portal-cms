package com.mediaportal.cms.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mediaportal.cms.dto.PopularContentItem;
import com.mediaportal.cms.service.PopularityService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * REST API для получения рейтинга популярного контента за текущий час.
 */
@RestController
@RequestMapping("/api/v1/popular")
@Tag(name = "Популярный контент", description = "Рейтинг просмотров на базе Redis Sorted Sets")
public class PopularContentController {

    private final PopularityService popularityService;

    public PopularContentController(PopularityService popularityService) {
        this.popularityService = popularityService;
    }

    @GetMapping
    @Operation(summary = "Получить топ популярного контента за текущий час")
    @ApiResponse(responseCode = "200", description = "Рейтинг успешно получен")
    public ResponseEntity<List<PopularContentItem>> getTopPopular(
            @Parameter(description = "Количество материалов в рейтинге (от 1 до 50)", example = "10")
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(popularityService.getTopPopular(limit));
    }
}