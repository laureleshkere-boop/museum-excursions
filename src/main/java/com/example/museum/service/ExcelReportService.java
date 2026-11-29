package com.example.museum.service;

import com.example.museum.dto.ExhibitionSummaryRow;
import com.example.museum.dto.GuideLoadRow;
import com.example.museum.dto.SummaryReport;
import com.example.museum.model.Excursion;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Формирование отчётов в формате Excel (.xlsx) с помощью Apache POI.
 * Каждый метод строит книгу в памяти и возвращает её содержимое в виде массива байтов.
 */
@Service
public class ExcelReportService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    /** Excel хранит дату как число дней, прошедших с этой даты. */
    private static final LocalDate EXCEL_EPOCH = LocalDate.of(1899, 12, 30);

    // ------------------------------------------------------------------ расписание

    public byte[] schedule(List<Excursion> rows, LocalDate from, LocalDate to, String filters) {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Styles st = new Styles(wb);
            Sheet sheet = wb.createSheet("Расписание");
            setWidths(sheet, 6, 13, 9, 42, 32, 24);

            int header = intro(sheet, st, "Расписание экскурсий", from, to, filters, 6);
            writeHeader(sheet, st, header, "№", "Дата", "Время", "Тема", "Выставка", "Гид");

            int first = header + 1;
            int r = first;
            int n = 1;
            for (Excursion e : rows) {
                Row row = sheet.createRow(r++);
                put(row, 0, n++, st.integer);
                put(row, 1, excelDate(e.getDateTime().toLocalDate()), st.date);
                put(row, 2, excelTime(e.getDateTime().toLocalTime()), st.time);
                put(row, 3, e.getTopic(), st.text);
                put(row, 4, e.getExhibition().getName(), st.text);
                put(row, 5, e.getGuide().getFullName(), st.text);
            }
            int last = r - 1;

            // итоговая строка: подпись объединена на первые три колонки
            Row total = sheet.createRow(r);
            put(total, 0, "Всего экскурсий", st.totalText);
            blank(total, 1, st.totalText);
            blank(total, 2, st.totalText);
            sheet.addMergedRegion(new CellRangeAddress(r, r, 0, 2));
            if (rows.isEmpty()) {
                put(total, 3, 0, st.totalNumber);
            } else {
                formula(total, 3, "COUNTA(" + range(first, last, 1) + ")", st.totalNumber);
            }
            blank(total, 4, st.totalText);
            blank(total, 5, st.totalText);

            sheet.createFreezePane(0, header + 1);
            if (!rows.isEmpty()) {
                sheet.setAutoFilter(new CellRangeAddress(header, last, 0, 5));
            }
            landscape(sheet);
            return toBytes(wb);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // ------------------------------------------------------------------ загрузка гидов

    public byte[] guideLoad(List<GuideLoadRow> rows, LocalDate from, LocalDate to) {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Styles st = new Styles(wb);
            Sheet sheet = wb.createSheet("Загрузка гидов");
            setWidths(sheet, 6, 32, 36, 20);

            int header = intro(sheet, st, "Отчёт по загрузке гидов", from, to, null, 4);
            writeHeader(sheet, st, header, "№", "Гид", "Специализация", "Экскурсий за период");

            int first = header + 1;
            int r = first;
            int n = 1;
            for (GuideLoadRow g : rows) {
                Row row = sheet.createRow(r++);
                put(row, 0, n++, st.integer);
                put(row, 1, g.fullName(), st.text);
                put(row, 2, g.specialization() != null ? g.specialization() : "—", st.text);
                put(row, 3, g.excursions(), st.integer);
            }
            int last = r - 1;

            Row total = sheet.createRow(r);
            put(total, 0, "Всего экскурсий", st.totalText);
            blank(total, 1, st.totalText);
            blank(total, 2, st.totalText);
            sheet.addMergedRegion(new CellRangeAddress(r, r, 0, 2));
            if (rows.isEmpty()) {
                put(total, 3, 0, st.totalNumber);
            } else {
                formula(total, 3, "SUM(" + range(first, last, 3) + ")", st.totalNumber);
            }

            sheet.createFreezePane(0, header + 1);
            landscape(sheet);
            return toBytes(wb);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // ------------------------------------------------------------------ сводный отчёт

    public byte[] summary(SummaryReport report) {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Styles st = new Styles(wb);
            Sheet sheet = wb.createSheet("Сводный отчёт");
            setWidths(sheet, 6, 34, 14, 10, 10, 17, 17);

            int r = intro(sheet, st, "Сводный отчёт по экскурсионной деятельности",
                    report.from(), report.to(), null, 7);

            // блок показателей
            Row ind = sheet.createRow(r++);
            put(ind, 1, "Показатель", st.header);
            put(ind, 2, "Значение", st.header);
            r = indicator(sheet, st, r, "Всего экскурсий", report.totalExcursions());
            r = indicator(sheet, st, r, "Выставок с экскурсиями", report.exhibitionsInvolved());
            r = indicator(sheet, st, r, "Задействовано гидов", report.guidesInvolved());
            r++; // пустая строка

            // таблица по выставкам
            Row section = sheet.createRow(r);
            put(section, 0, "Экскурсии по выставкам", st.section);
            sheet.addMergedRegion(new CellRangeAddress(r, r, 0, 6));
            r++;

            int header = r;
            writeHeader(sheet, st, header, "№", "Выставка", "Экскурсий", "Доля", "Гидов",
                    "Первая экскурсия", "Последняя экскурсия");

            int first = header + 1;
            r = first;
            int n = 1;
            for (ExhibitionSummaryRow x : report.rows()) {
                Row row = sheet.createRow(r++);
                put(row, 0, n++, st.integer);
                put(row, 1, x.name(), st.text);
                put(row, 2, x.excursions(), st.integer);
                put(row, 3, x.share(), st.percent);
                put(row, 4, x.guides(), st.integer);
                if (x.firstDate() != null) {
                    put(row, 5, excelDate(x.firstDate()), st.date);
                    put(row, 6, excelDate(x.lastDate()), st.date);
                } else {
                    put(row, 5, "—", st.center);
                    put(row, 6, "—", st.center);
                }
            }
            int last = r - 1;

            Row total = sheet.createRow(r);
            put(total, 0, "Итого", st.totalText);
            blank(total, 1, st.totalText);
            sheet.addMergedRegion(new CellRangeAddress(r, r, 0, 1));
            if (report.rows().isEmpty()) {
                put(total, 2, 0, st.totalNumber);
                put(total, 3, 0, st.totalPercent);
            } else {
                formula(total, 2, "SUM(" + range(first, last, 2) + ")", st.totalNumber);
                formula(total, 3, "SUM(" + range(first, last, 3) + ")", st.totalPercent);
            }
            blank(total, 4, st.totalText);
            blank(total, 5, st.totalText);
            blank(total, 6, st.totalText);

            landscape(sheet);
            return toBytes(wb);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // ------------------------------------------------------------------ вспомогательные методы

    /** Заголовок отчёта, период, фильтры и время формирования. Возвращает номер строки шапки таблицы. */
    private int intro(Sheet sheet, Styles st, String title, LocalDate from, LocalDate to,
                      String filters, int columns) {
        int r = 0;
        Row titleRow = sheet.createRow(r);
        titleRow.setHeightInPoints(24);
        r = textRow(sheet, titleRow, r, title, st.title, columns);
        r = textRow(sheet, sheet.createRow(r), r,
                "Период: " + from.format(DATE_FMT) + " — " + to.format(DATE_FMT), st.subtitle, columns);
        if (filters != null) {
            r = textRow(sheet, sheet.createRow(r), r, "Фильтры: " + filters, st.subtitle, columns);
        }
        r = textRow(sheet, sheet.createRow(r), r,
                "Сформировано: " + LocalDateTime.now().format(DATE_TIME_FMT), st.subtitle, columns);
        return r + 1; // одна пустая строка перед таблицей
    }

    private int textRow(Sheet sheet, Row row, int rowIndex, String text, CellStyle style, int columns) {
        put(row, 0, text, style);
        sheet.addMergedRegion(new CellRangeAddress(rowIndex, rowIndex, 0, columns - 1));
        return rowIndex + 1;
    }

    private void writeHeader(Sheet sheet, Styles st, int rowIndex, String... titles) {
        Row row = sheet.createRow(rowIndex);
        row.setHeightInPoints(30);
        for (int i = 0; i < titles.length; i++) {
            put(row, i, titles[i], st.header);
        }
    }

    private int indicator(Sheet sheet, Styles st, int rowIndex, String label, long value) {
        Row row = sheet.createRow(rowIndex);
        put(row, 1, label, st.text);
        put(row, 2, value, st.integer);
        return rowIndex + 1;
    }

    private static void setWidths(Sheet sheet, int... widthsInChars) {
        for (int i = 0; i < widthsInChars.length; i++) {
            sheet.setColumnWidth(i, widthsInChars[i] * 256);
        }
    }

    /** Адрес диапазона данных одной колонки, например «D6:D10». Строки передаются с нуля. */
    private static String range(int firstRow, int lastRow, int column) {
        return new CellRangeAddress(firstRow, lastRow, column, column).formatAsString();
    }

    private static void landscape(Sheet sheet) {
        sheet.getPrintSetup().setLandscape(true);
        sheet.setFitToPage(true);
        sheet.getPrintSetup().setFitWidth((short) 1);
        sheet.getPrintSetup().setFitHeight((short) 0);
    }

    private static Cell put(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
        return cell;
    }

    private static Cell put(Row row, int column, double value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
        return cell;
    }

    private static void blank(Row row, int column, CellStyle style) {
        row.createCell(column).setCellStyle(style);
    }

    private static void formula(Row row, int column, String formula, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellFormula(formula);
        cell.setCellStyle(style);
    }

    private static double excelDate(LocalDate date) {
        return ChronoUnit.DAYS.between(EXCEL_EPOCH, date);
    }

    /** Время в Excel — доля суток (0.5 = 12:00). */
    private static double excelTime(LocalTime time) {
        return time.toSecondOfDay() / 86400.0;
    }

    /** Считает формулы (чтобы в файле были готовые значения) и отдаёт книгу в виде байтов. */
    private static byte[] toBytes(XSSFWorkbook wb) throws IOException {
        wb.getCreationHelper().createFormulaEvaluator().evaluateAll();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        wb.write(out);
        return out.toByteArray();
    }

    // ------------------------------------------------------------------ стили

    private static final class Styles {
        final CellStyle title;
        final CellStyle subtitle;
        final CellStyle section;
        final CellStyle header;
        final CellStyle text;
        final CellStyle center;
        final CellStyle integer;
        final CellStyle date;
        final CellStyle time;
        final CellStyle percent;
        final CellStyle totalText;
        final CellStyle totalNumber;
        final CellStyle totalPercent;

        Styles(Workbook wb) {
            DataFormat fmt = wb.createDataFormat();

            Font bold = wb.createFont();
            bold.setBold(true);

            Font titleFont = wb.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);

            Font grey = wb.createFont();
            grey.setItalic(true);
            grey.setColor(IndexedColors.GREY_50_PERCENT.getIndex());

            title = wb.createCellStyle();
            title.setFont(titleFont);
            title.setVerticalAlignment(VerticalAlignment.CENTER);

            subtitle = wb.createCellStyle();
            subtitle.setFont(grey);

            section = wb.createCellStyle();
            section.setFont(bold);

            header = bordered(wb);
            header.setFont(bold);
            header.setAlignment(HorizontalAlignment.CENTER);
            header.setWrapText(true);
            header.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
            header.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            text = bordered(wb);
            text.setWrapText(true);

            center = bordered(wb);
            center.setAlignment(HorizontalAlignment.CENTER);

            integer = bordered(wb);
            integer.setAlignment(HorizontalAlignment.CENTER);
            integer.setDataFormat(fmt.getFormat("0"));

            date = bordered(wb);
            date.setAlignment(HorizontalAlignment.CENTER);
            date.setDataFormat(fmt.getFormat("dd.mm.yyyy"));

            time = bordered(wb);
            time.setAlignment(HorizontalAlignment.CENTER);
            time.setDataFormat(fmt.getFormat("hh:mm"));

            percent = bordered(wb);
            percent.setAlignment(HorizontalAlignment.CENTER);
            percent.setDataFormat(fmt.getFormat("0.0%"));

            totalText = bordered(wb);
            totalText.setFont(bold);
            totalText.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            totalText.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            totalNumber = bordered(wb);
            totalNumber.cloneStyleFrom(totalText);
            totalNumber.setAlignment(HorizontalAlignment.CENTER);
            totalNumber.setDataFormat(fmt.getFormat("0"));

            totalPercent = bordered(wb);
            totalPercent.cloneStyleFrom(totalText);
            totalPercent.setAlignment(HorizontalAlignment.CENTER);
            totalPercent.setDataFormat(fmt.getFormat("0.0%"));
        }

        private static CellStyle bordered(Workbook wb) {
            CellStyle style = wb.createCellStyle();
            style.setBorderTop(BorderStyle.THIN);
            style.setBorderBottom(BorderStyle.THIN);
            style.setBorderLeft(BorderStyle.THIN);
            style.setBorderRight(BorderStyle.THIN);
            style.setVerticalAlignment(VerticalAlignment.CENTER);
            return style;
        }
    }
}
