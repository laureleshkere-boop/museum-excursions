package com.example.museum.exception;

/**
 * Нарушено правило планирования экскурсии (гид занят, дата вне периода выставки, дата в прошлом).
 */
public class ScheduleConflictException extends BusinessRuleException {

    public ScheduleConflictException(String field, String message) {
        super(field, message);
    }
}
