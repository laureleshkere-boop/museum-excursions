package com.example.museum.dto;

import java.time.LocalDate;
import java.util.List;

/** Сводный отчёт по экскурсионной деятельности за период. */
public record SummaryReport(LocalDate from, LocalDate to,
                            long totalExcursions,
                            long exhibitionsInvolved,
                            long guidesInvolved,
                            List<ExhibitionSummaryRow> rows) {
}
