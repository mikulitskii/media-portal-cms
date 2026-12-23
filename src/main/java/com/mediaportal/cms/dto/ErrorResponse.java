package com.mediaportal.cms.dto;

import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Единообразный ответ API при возникновении ошибки.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Единообразный ответ об ошибке")
public class ErrorResponse {

    @Schema(description = "Время возникновения ошибки")
    private LocalDateTime timestamp;

    @Schema(description = "HTTP-статус", example = "400")
    private int status;

    @Schema(description = "Краткое название ошибки", example = "Bad Request")
    private String error;

    @Schema(description = "Подробное сообщение", example = "Ошибка валидации входных данных")
    private String message;

    @Schema(description = "URL запроса", example = "/api/v1/articles")
    private String path;

    @Schema(description = "Ошибки по конкретным полям (для 400 Bad Request)")
    private Map<String, String> fieldErrors;

    public ErrorResponse() {
    }

    public ErrorResponse(int status, String error, String message, String path, Map<String, String> fieldErrors) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.fieldErrors = fieldErrors;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }

    public void setFieldErrors(Map<String, String> fieldErrors) {
        this.fieldErrors = fieldErrors;
    }
}