package com.example.museum.exception;

/**
 * Нарушено бизнес-правило. Содержит имя поля формы, к которому нужно привязать
 * сообщение об ошибке, чтобы пользователь увидел его рядом с нужным полем.
 */
public class BusinessRuleException extends RuntimeException {

    private final String field;

    public BusinessRuleException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
