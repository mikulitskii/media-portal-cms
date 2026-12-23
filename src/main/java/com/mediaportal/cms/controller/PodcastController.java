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
import com.mediaportal.cms.dto.PodcastEpisodeRequest;
import com.mediaportal.cms.dto.PodcastEpisodeResponse;
import com.mediaportal.cms.dto.PodcastRequest;
import com.mediaportal.cms.dto.PodcastResponse;
import com.mediaportal.cms.service.PodcastService;
import com.mediaportal.cms.service.PopularityService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST API для работы с подкастами и их эпизодами.
 */
@RestController
@RequestMapping("/api/v1/podcasts")
@Tag(name = "Подкасты", description = "CRUD-операции с подкастами и эпизодами")
public class PodcastController {

    private final PodcastService podcastService;
    private final PopularityService popularityService;

    public PodcastController(PodcastService podcastService, PopularityService popularityService) {
        this.podcastService = podcastService;
        this.popularityService = popularityService;
    }

    @GetMapping
    @Operation(summary = "Получить список всех подкастов с эпизодами")
    @ApiResponse(responseCode = "200", description = "Список подкастов успешно получен")
    public ResponseEntity<List<PodcastResponse>> getAll() {
        return ResponseEntity.ok(podcastService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить подкаст по ID", description = "Кэшируется в Redis и увеличивает счётчик просмотров")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Подкаст найден"),
            @ApiResponse(responseCode = "404", description = "Подкаст не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<PodcastResponse> getById(@PathVariable Long id) {
        PodcastResponse response = podcastService.findById(id);
        popularityService.recordView(PopularityService.TYPE_PODCAST, id);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Создать новый подкаст", description = "Можно сразу передать список эпизодов")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Подкаст успешно создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации входных данных",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Повторяющийся номер эпизода",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<PodcastResponse> create(@Valid @RequestBody PodcastRequest request) {
        PodcastResponse created = podcastService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить подкаст по ID",
            description = "Обновляет заголовок (и заменяет эпизоды, если передан непустой список) и сбрасывает кэш")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Подкаст успешно обновлён"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации входных данных",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Подкаст не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Повторяющийся номер эпизода",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<PodcastResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody PodcastRequest request) {
        return ResponseEntity.ok(podcastService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить подкаст по ID", description = "Удаляет подкаст вместе со всеми его эпизодами")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Подкаст успешно удалён"),
            @ApiResponse(responseCode = "404", description = "Подкаст не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        podcastService.delete(id);
        popularityService.removeContent(PopularityService.TYPE_PODCAST, id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{podcastId}/episodes")
    @Operation(summary = "Добавить эпизод в подкаст")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Эпизод успешно добавлен"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации входных данных",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Подкаст не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Эпизод с таким номером уже существует",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<PodcastEpisodeResponse> addEpisode(
            @PathVariable Long podcastId,
            @Valid @RequestBody PodcastEpisodeRequest request) {
        PodcastEpisodeResponse created = podcastService.addEpisode(podcastId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{podcastId}/episodes/{episodeId}")
    @Operation(summary = "Обновить эпизод подкаста")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Эпизод успешно обновлён"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации входных данных",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Подкаст или эпизод не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Эпизод с таким номером уже существует",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<PodcastEpisodeResponse> updateEpisode(
            @PathVariable Long podcastId,
            @PathVariable Long episodeId,
            @Valid @RequestBody PodcastEpisodeRequest request) {
        return ResponseEntity.ok(podcastService.updateEpisode(podcastId, episodeId, request));
    }

    @DeleteMapping("/{podcastId}/episodes/{episodeId}")
    @Operation(summary = "Удалить эпизод из подкаста")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Эпизод успешно удалён"),
            @ApiResponse(responseCode = "404", description = "Подкаст или эпизод не найден",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteEpisode(
            @PathVariable Long podcastId,
            @PathVariable Long episodeId) {
        podcastService.deleteEpisode(podcastId, episodeId);
        return ResponseEntity.noContent().build();
    }
}