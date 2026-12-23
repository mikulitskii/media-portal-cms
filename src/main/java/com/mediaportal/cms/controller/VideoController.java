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

import com.mediaportal.cms.dto.ErrorResponse;
import com.mediaportal.cms.dto.VideoRequest;
import com.mediaportal.cms.dto.VideoResponse;
import com.mediaportal.cms.service.PopularityService;
import com.mediaportal.cms.service.VideoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST API для работы с видео.
 */
@RestController
@RequestMapping("/api/v1/videos")
@Tag(name = "Видео", description = "CRUD-операции с видеоматериалами медиапортала")
public class VideoController {

    private final VideoService videoService;
    private final PopularityService popularityService;

    public VideoController(VideoService videoService, PopularityService popularityService) {
        this.videoService = videoService;
        this.popularityService = popularityService;
    }

    @GetMapping
    @Operation(summary = "Получить список всех видео")
    @ApiResponse(responseCode = "200", description = "Список видео успешно получен")
    public ResponseEntity<List<VideoResponse>> getAll() {
        return ResponseEntity.ok(videoService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить видео по ID", description = "Кэшируется в Redis и увеличивает счётчик просмотров")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Видео найдено"),
            @ApiResponse(responseCode = "404", description = "Видео не найдено",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<VideoResponse> getById(@PathVariable Long id) {
        VideoResponse response = videoService.findById(id);
        popularityService.recordView(PopularityService.TYPE_VIDEO, id);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Создать новое видео")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Видео успешно создано"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации входных данных",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<VideoResponse> create(@Valid @RequestBody VideoRequest request) {
        VideoResponse created = videoService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить видео по ID", description = "Обновляет видео и сбрасывает его кэш в Redis")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Видео успешно обновлено"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации входных данных",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Видео не найдено",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<VideoResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody VideoRequest request) {
        return ResponseEntity.ok(videoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить видео по ID", description = "Удаляет видео, очищает кэш и убирает его из рейтинга")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Видео успешно удалено"),
            @ApiResponse(responseCode = "404", description = "Видео не найдено",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        videoService.delete(id);
        popularityService.removeContent(PopularityService.TYPE_VIDEO, id);
        return ResponseEntity.noContent().build();
    }
}