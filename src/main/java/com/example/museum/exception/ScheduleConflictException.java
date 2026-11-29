package com.example.museum.exception;

/**
 * Нарушено правило планирования (гид занят, дата вне периода выставки, дата в прошлом).
 * Содержит имя поля формы, к которому нужно привязать сообщение об ошибке.
 */
public class ScheduleConflictException extends RuntimeException {

    private final String field;

    public ScheduleConflictException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
