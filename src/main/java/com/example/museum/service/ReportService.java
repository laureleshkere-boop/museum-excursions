package com.example.museum.service;

import com.example.museum.dto.ExhibitionSummaryRow;
import com.example.museum.dto.GuideLoadRow;
import com.example.museum.dto.SummaryReport;
import com.example.museum.model.Excursion;
import com.example.museum.model.Exhibition;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Сбор данных для отчётов. Одни и те же данные показываются на экране
 * и выгружаются в Excel (см. ExcelReportService).
 */
@Service
public class ReportService {

    private final ExcursionService excursionService;
    private final ExhibitionService exhibitionService;
    private final GuideService guideService;

    public ReportService(ExcursionService excursionService,
                         ExhibitionService exhibitionService,
                         GuideService guideService) {
        this.excursionService = excursionService;
        this.exhibitionService = exhibitionService;
        this.guideService = guideService;
    }

    /** Расписание экскурсий за период (необязательно — по выставке и гиду). */
    public List<Excursion> schedule(Long exhibitionId, Long guideId, LocalDate from, LocalDate to) {
        return excursionService.search(exhibitionId, guideId, from, to);
    }

    /** Текст о применённых фильтрах для шапки отчёта; null, если фильтров нет. */
    public String scheduleFilterText(Long exhibitionId, Long guideId) {
        List<String> parts = new ArrayList<>();
        if (exhibitionId != null) {
            parts.add("выставка — " + exhibitionService.getById(exhibitionId).getName());
        }
        if (guideId != null) {
            parts.add("гид — " + guideService.getById(guideId).getFullName());
        }
        return parts.isEmpty() ? null : String.join("; ", parts);
    }

    /** Загрузка гидов: сколько экскурсий у каждого за период (гиды без экскурсий — с нулём). */
    public List<GuideLoadRow> guideLoad(LocalDate from, LocalDate to) {
        Map<Long, Long> counts = excursionService.search(null, null, from, to).stream()
                .collect(Collectors.groupingBy(e -> e.getGuide().getId(), Collectors.counting()));

        return guideService.findAll().stream()
                .map(g -> new GuideLoadRow(g.getId(), g.getFullName(), g.getSpecialization(),
                        counts.getOrDefault(g.getId(), 0L)))
                .sorted(Comparator.comparingLong(GuideLoadRow::excursions).reversed()
                        .thenComparing(GuideLoadRow::fullName))
                .toList();
    }

    /** Сводный отчёт: итоги за период и разбивка по выставкам. */
    public SummaryReport summary(LocalDate from, LocalDate to) {
        List<Excursion> excursions = excursionService.search(null, null, from, to);
        long total = excursions.size();

        Map<Long, List<Excursion>> byExhibition = excursions.stream()
                .collect(Collectors.groupingBy(e -> e.getExhibition().getId()));

        List<ExhibitionSummaryRow> rows = new ArrayList<>();
        for (Exhibition exhibition : exhibitionService.findAll()) {
            List<Excursion> list = byExhibition.getOrDefault(exhibition.getId(), List.of());
            long count = list.size();
            long guides = list.stream().map(e -> e.getGuide().getId()).distinct().count();
            LocalDate first = list.stream().map(e -> e.getDateTime().toLocalDate())
                    .min(Comparator.naturalOrder()).orElse(null);
            LocalDate last = list.stream().map(e -> e.getDateTime().toLocalDate())
                    .max(Comparator.naturalOrder()).orElse(null);
            double share = total == 0 ? 0 : (double) count / total;
            rows.add(new ExhibitionSummaryRow(exhibition.getId(), exhibition.getName(),
                    count, share, guides, first, last));
        }
        rows.sort(Comparator.comparingLong(ExhibitionSummaryRow::excursions).reversed()
                .thenComparing(ExhibitionSummaryRow::name));

        long guidesInvolved = excursions.stream().map(e -> e.getGuide().getId()).distinct().count();
        return new SummaryReport(from, to, total, byExhibition.size(), guidesInvolved, rows);
    }
}
