package com.mediaportal.cms.exception;

/**
 * Исключение для ситуаций, когда запрашиваемый объект не найден в БД (HTTP 404).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}