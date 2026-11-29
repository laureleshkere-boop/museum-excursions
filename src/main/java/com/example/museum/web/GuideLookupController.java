package com.example.museum.web;

import com.example.museum.model.Guide;
import com.example.museum.service.ExcursionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** JSON-эндпоинт для формы: какие гиды свободны в выбранные дату и время. */
@RestController
public class GuideLookupController {

    public record GuideOption(Long id, String fullName, String specialization) {
        static GuideOption of(Guide g) {
            return new GuideOption(g.getId(), g.getFullName(), g.getSpecialization());
        }
    }

    private final ExcursionService excursionService;

    public GuideLookupController(ExcursionService excursionService) {
        this.excursionService = excursionService;
    }

    @GetMapping("/guides/free")
    public List<GuideOption> freeGuides(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time,
            @RequestParam(required = false) Long excludeId) {
        return excursionService.findFreeGuides(LocalDateTime.of(date, time), excludeId)
                .stream().map(GuideOption::of).toList();
    }
}
