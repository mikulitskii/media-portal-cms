package com.mediaportal.cms.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mediaportal.cms.dto.ArticleRequest;
import com.mediaportal.cms.dto.ArticleResponse;
import com.mediaportal.cms.dto.ErrorResponse;
import com.mediaportal.cms.service.ArticleService;
import com.mediaportal.cms.service.PopularityService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST API для работы со статьями.
 */
@RestController
@RequestMapping("/api/v1/articles")
@Tag(name = "Статьи", description = "CRUD-операции со статьями медиапортала")
public class ArticleController {

    private final ArticleService articleService;
    private final PopularityService popularityService;

    public ArticleController(ArticleService articleService, PopularityService popularityService) {
        this.articleService = articleService;
        this.popularityService = popularityService;
    }

    @GetMapping
    @Operation(summary = "Получить список всех статей")
    @ApiResponse(responseCode = "200", description = "Список статей успешно получен")
    public ResponseEntity<List<ArticleResponse>> getAll() {
        return ResponseEntity.ok(articleService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить статью по ID", description = "Кэшируется в Redis и увеличивает счётчик просмотров")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Статья найдена"),
            @ApiResponse(responseCode = "404", description = "Статья не найдена",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ArticleResponse> getById(@PathVariable Long id) {
        ArticleResponse response = articleService.findById(id);
        // Считаем просмотр в контроллере, чтобы он учитывался даже при попадании в @Cacheable кэш
        popularityService.recordView(PopularityService.TYPE_ARTICLE, id);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Создать новую статью")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Статья успешно создана"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации входных данных",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ArticleResponse> create(@Valid @RequestBody ArticleRequest request) {
        ArticleResponse created = articleService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить статью по ID", description = "Обновляет статью и сбрасывает её кэш в Redis")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Статья успешно обновлена"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации входных данных",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Статья не найдена",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ArticleResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ArticleRequest request) {
        return ResponseEntity.ok(articleService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить статью по ID", description = "Удаляет статью, очищает кэш и убирает её из рейтинга")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Статья успешно удалена"),
            @ApiResponse(responseCode = "404", description = "Статья не найдена",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        articleService.delete(id);
        popularityService.removeContent(PopularityService.TYPE_ARTICLE, id);
        return ResponseEntity.noContent().build();
    }
}