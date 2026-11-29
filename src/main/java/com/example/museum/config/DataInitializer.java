package com.example.museum.config;

import com.example.museum.model.Excursion;
import com.example.museum.model.Exhibition;
import com.example.museum.model.Guide;
import com.example.museum.repository.ExcursionRepository;
import com.example.museum.repository.ExhibitionRepository;
import com.example.museum.repository.GuideRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Тестовые данные. Добавляются только если в БД ещё нет ни выставок, ни гидов,
 * поэтому при перезапуске приложения уже сохранённые данные не затираются и не дублируются.
 * Даты считаются от текущего дня, чтобы расписание не оказывалось в прошлом.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final ExhibitionRepository exhibitionRepository;
    private final GuideRepository guideRepository;
    private final ExcursionRepository excursionRepository;

    public DataInitializer(ExhibitionRepository exhibitionRepository,
                           GuideRepository guideRepository,
                           ExcursionRepository excursionRepository) {
        this.exhibitionRepository = exhibitionRepository;
        this.guideRepository = guideRepository;
        this.excursionRepository = excursionRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (exhibitionRepository.count() > 0 || guideRepository.count() > 0) {
            return;
        }

        LocalDate today = LocalDate.now();

        Exhibition egypt = exhibitionRepository.save(new Exhibition(
                "Древний Египет", "Культура и религия Древнего Египта", "Зал 1, первый этаж",
                today.minusDays(30), today.plusDays(60)));
        Exhibition impress = exhibitionRepository.save(new Exhibition(
                "Импрессионисты Франции", "Живопись XIX века", "Зал 2, второй этаж",
                today.minusDays(10), today.plusDays(90)));
        Exhibition sculpture = exhibitionRepository.save(new Exhibition(
                "Современная скульптура", "Скульптура XXI века", "Зал 3, второй этаж",
                today.minusDays(5), today.plusDays(45)));

        Guide ivanova = guideRepository.save(new Guide(
                "Иванова", "Анна", "Живопись XIX века", "ivanova@museum.example"));
        Guide petrov = guideRepository.save(new Guide(
                "Петров", "Сергей", "Древний мир, археология", "petrov@museum.example"));
        Guide sidorova = guideRepository.save(new Guide(
                "Сидорова", "Наталья", "Современное искусство", "sidorova@museum.example"));
        Guide kozlov = guideRepository.save(new Guide(
                "Козлов", "Дмитрий", "Скульптура и материалы", "kozlov@museum.example"));

        excursionRepository.save(new Excursion("Шедевры импрессионизма",
                at(today.plusDays(1), 10, 0), impress, ivanova));
        excursionRepository.save(new Excursion("Тайны гробниц фараонов",
                at(today.plusDays(1), 14, 0), egypt, petrov));
        excursionRepository.save(new Excursion("Скульптура XXI века",
                at(today.plusDays(2), 11, 30), sculpture, sidorova));
        excursionRepository.save(new Excursion("Мифы Древнего Египта",
                at(today.plusDays(3), 12, 0), egypt, petrov));
    }

    private static LocalDateTime at(LocalDate date, int hour, int minute) {
        return LocalDateTime.of(date, LocalTime.of(hour, minute));
    }
}
