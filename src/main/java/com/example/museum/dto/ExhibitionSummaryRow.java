package com.example.museum.dto;

import java.time.LocalDate;

/**
 * Строка сводного отчёта по одной выставке за период.
 *
 * @param share     доля экскурсий выставки от всех экскурсий периода (0..1)
 * @param guides    сколько разных гидов вели экскурсии по этой выставке
 * @param firstDate дата первой экскурсии периода (null, если экскурсий нет)
 * @param lastDate  дата последней экскурсии периода (null, если экскурсий нет)
 */
public record ExhibitionSummaryRow(Long exhibitionId, String name, long excursions, double share,
                                   long guides, LocalDate firstDate, LocalDate lastDate) {
}
