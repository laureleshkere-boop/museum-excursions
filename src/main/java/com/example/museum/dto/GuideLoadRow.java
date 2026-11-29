package com.example.museum.dto;

/** Строка отчёта «Загрузка гидов»: сколько экскурсий ведёт гид за период. */
public record GuideLoadRow(Long guideId, String fullName, String specialization, long excursions) {
}
