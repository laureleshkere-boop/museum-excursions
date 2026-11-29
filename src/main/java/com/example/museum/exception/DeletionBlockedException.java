package com.example.museum.exception;

/** Запись нельзя удалить, потому что на неё ссылаются другие записи (например, экскурсии). */
public class DeletionBlockedException extends RuntimeException {

    public DeletionBlockedException(String message) {
        super(message);
    }
}
