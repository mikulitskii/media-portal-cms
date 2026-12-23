package com.mediaportal.cms.exception;

/**
 * Исключение при конфликте уникальности данных, например, дублирующемся номере эпизода (HTTP 409).
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}