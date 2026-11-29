package com.example.museum.web;

import com.example.museum.dto.GuideLoadRow;
import com.example.museum.dto.SummaryReport;
import com.example.museum.model.Excursion;
import com.example.museum.service.ExcelReportService;
import com.example.museum.service.ExhibitionService;
import com.example.museum.service.GuideService;
import com.example.museum.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

/**
 * Раздел «Отчёты»: каждый отчёт можно посмотреть на экране и скачать в Excel.
 * Пара адресов у каждого отчёта: /reports/имя (страница) и /reports/имя/xlsx (файл).
 */
@Controller
@RequestMapping("/reports")
public class ReportController {

    private static final MediaType XLSX =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    /** Период отчёта по умолчанию — 30 дней вперёд от сегодняшнего дня. */
    private static final int DEFAULT_PERIOD_DAYS = 30;

    private final ReportService reportService;
    private final ExcelReportService excelReportService;
    private final ExhibitionService exhibitionService;
    private final GuideService guideService;

    public ReportController(ReportService reportService,
                            ExcelReportService excelReportService,
                            ExhibitionService exhibitionService,
                            GuideService guideService) {
        this.reportService = reportService;
        this.excelReportService = excelReportService;
        this.exhibitionService = exhibitionService;
        this.guideService = guideService;
    }

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "reports";
    }

    /** Период отчёта: пустые значения заменяются значениями по умолчанию, перепутанные даты меняются местами. */
    private record Period(LocalDate from, LocalDate to, boolean swapped) {
        static Period of(LocalDate from, LocalDate to) {
            LocalDate f = from != null ? from : LocalDate.now();
            LocalDate t = to != null ? to : f.plusDays(DEFAULT_PERIOD_DAYS);
            return f.isAfter(t) ? new Period(t, f, true) : new Period(f, t, false);
        }
    }

    private void addPeriod(Model model, Period period) {
        model.addAttribute("from", period.from());
        model.addAttribute("to", period.to());
        if (period.swapped()) {
            model.addAttribute("notice", "Дата «С» была позже даты «По» — период поменян местами.");
        }
    }

    // ------------------------------------------------------------------ главная страница раздела

    @GetMapping
    public String index() {
        return "reports/index";
    }

    // ------------------------------------------------------------------ расписание экскурсий

    @GetMapping("/schedule")
    public String schedule(@RequestParam(required = false) Long exhibitionId,
                           @RequestParam(required = false) Long guideId,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                           Model model) {
        Period period = Period.of(from, to);
        addPeriod(model, period);
        model.addAttribute("rows", reportService.schedule(exhibitionId, guideId, period.from(), period.to()));
        model.addAttribute("exhibitions", exhibitionService.findAll());
        model.addAttribute("guides", guideService.findAll());
        model.addAttribute("exhibitionId", exhibitionId);
        model.addAttribute("guideId", guideId);
        return "reports/schedule";
    }

    @GetMapping("/schedule/xlsx")
    public ResponseEntity<byte[]> scheduleXlsx(
            @RequestParam(required = false) Long exhibitionId,
            @RequestParam(required = false) Long guideId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        Period period = Period.of(from, to);
        List<Excursion> rows = reportService.schedule(exhibitionId, guideId, period.from(), period.to());
        String filters = reportService.scheduleFilterText(exhibitionId, guideId);
        byte[] file = excelReportService.schedule(rows, period.from(), period.to(), filters);
        return xlsx(file, "Расписание_экскурсий", period);
    }

    // ------------------------------------------------------------------ загрузка гидов

    @GetMapping("/guide-load")
    public String guideLoad(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Model model) {
        Period period = Period.of(from, to);
        addPeriod(model, period);
        List<GuideLoadRow> rows = reportService.guideLoad(period.from(), period.to());
        model.addAttribute("rows", rows);
        model.addAttribute("total", rows.stream().mapToLong(GuideLoadRow::excursions).sum());
        return "reports/guide-load";
    }

    @GetMapping("/guide-load/xlsx")
    public ResponseEntity<byte[]> guideLoadXlsx(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        Period period = Period.of(from, to);
        byte[] file = excelReportService.guideLoad(
                reportService.guideLoad(period.from(), period.to()), period.from(), period.to());
        return xlsx(file, "Загрузка_гидов", period);
    }

    // ------------------------------------------------------------------ сводный отчёт

    @GetMapping("/summary")
    public String summary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Model model) {
        Period period = Period.of(from, to);
        addPeriod(model, period);
        SummaryReport report = reportService.summary(period.from(), period.to());
        model.addAttribute("report", report);
        return "reports/summary";
    }

    @GetMapping("/summary/xlsx")
    public ResponseEntity<byte[]> summaryXlsx(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        Period period = Period.of(from, to);
        byte[] file = excelReportService.summary(reportService.summary(period.from(), period.to()));
        return xlsx(file, "Сводный_отчёт", period);
    }

    // ------------------------------------------------------------------ общее

    /** Ответ с файлом .xlsx; имя файла кодируется (RFC 5987), поэтому кириллица допустима. */
    private static ResponseEntity<byte[]> xlsx(byte[] file, String baseName, Period period) {
        String fileName = baseName + "_" + period.from() + "_" + period.to() + ".xlsx";
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(fileName, StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(XLSX)
                .contentLength(file.length)
                .body(file);
    }
}
