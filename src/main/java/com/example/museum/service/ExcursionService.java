package com.example.museum.service;

import com.example.museum.dto.ExcursionForm;
import com.example.museum.exception.ResourceNotFoundException;
import com.example.museum.exception.ScheduleConflictException;
import com.example.museum.model.Excursion;
import com.example.museum.model.Exhibition;
import com.example.museum.model.Guide;
import com.example.museum.repository.ExcursionRepository;
import com.example.museum.repository.ExhibitionRepository;
import com.example.museum.repository.GuideRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExcursionService {

    /** Значение excludeId для новой экскурсии (id никогда не бывает отрицательным). */
    private static final long NO_EXCURSION = -1L;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final ExcursionRepository excursionRepository;
    private final ExhibitionRepository exhibitionRepository;
    private final GuideRepository guideRepository;

    public ExcursionService(ExcursionRepository excursionRepository,
                            ExhibitionRepository exhibitionRepository,
                            GuideRepository guideRepository) {
        this.excursionRepository = excursionRepository;
        this.exhibitionRepository = exhibitionRepository;
        this.guideRepository = guideRepository;
    }

    /** Расписание с фильтрами; любой параметр можно не задавать (null). */
    @Transactional(readOnly = true)
    public List<Excursion> search(Long exhibitionId, Long guideId, LocalDate from, LocalDate to) {
        LocalDateTime fromDt = (from != null ? from : LocalDate.of(1900, 1, 1)).atStartOfDay();
        // «по» включительно: берём начало следующего дня
        LocalDateTime toDt = (to != null ? to : LocalDate.of(9998, 12, 31)).plusDays(1).atStartOfDay();
        return excursionRepository.search(exhibitionId, guideId, fromDt, toDt);
    }

    @Transactional(readOnly = true)
    public Excursion getById(Long id) {
        return excursionRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Экскурсия с id=" + id + " не найдена"));
    }

    /** Данные экскурсии в виде формы — для страницы редактирования. */
    @Transactional(readOnly = true)
    public ExcursionForm getFormById(Long id) {
        Excursion e = getById(id);
        ExcursionForm form = new ExcursionForm();
        form.setId(e.getId());
        form.setTopic(e.getTopic());
        form.setExhibitionId(e.getExhibition().getId());
        form.setGuideId(e.getGuide().getId());
        form.setDate(e.getDateTime().toLocalDate());
        form.setTime(e.getDateTime().toLocalTime());
        return form;
    }

    /**
     * Создание (id == null) или обновление экскурсии.
     * Проверяет правила планирования и бросает ScheduleConflictException при их нарушении.
     */
    @Transactional
    public Excursion save(ExcursionForm form) {
        boolean isNew = form.getId() == null;

        Exhibition exhibition = exhibitionRepository.findById(form.getExhibitionId())
                .orElseThrow(() -> new ResourceNotFoundException("Выставка не найдена"));
        Guide guide = guideRepository.findById(form.getGuideId())
                .orElseThrow(() -> new ResourceNotFoundException("Гид не найден"));

        LocalDateTime dateTime = LocalDateTime.of(form.getDate(), form.getTime());

        checkRules(isNew, form, exhibition, guide, dateTime);

        Excursion excursion = isNew
                ? new Excursion()
                : excursionRepository.findById(form.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Экскурсия с id=" + form.getId() + " не найдена"));

        excursion.setTopic(form.getTopic().trim());
        excursion.setDateTime(dateTime);
        excursion.setExhibition(exhibition);
        excursion.setGuide(guide);

        try {
            // saveAndFlush: ограничение уникальности БД проверяется сразу, а не при коммите
            return excursionRepository.saveAndFlush(excursion);
        } catch (DataIntegrityViolationException ex) {
            // два пользователя одновременно заняли одного гида на одно время
            throw new ScheduleConflictException("guideId", busyMessage(guide, dateTime));
        }
    }

    @Transactional
    public void delete(Long id) {
        if (!excursionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Экскурсия с id=" + id + " не найдена");
        }
        excursionRepository.deleteById(id);
    }

    /** Гиды, свободные в указанный момент. excludeExcursionId — редактируемая экскурсия (или null). */
    @Transactional(readOnly = true)
    public List<Guide> findFreeGuides(LocalDateTime dateTime, Long excludeExcursionId) {
        return guideRepository.findFreeAt(dateTime, excludeId(excludeExcursionId));
    }

    // ------------------------------------------------------------------ правила

    private void checkRules(boolean isNew, ExcursionForm form, Exhibition exhibition,
                            Guide guide, LocalDateTime dateTime) {
        LocalDate date = dateTime.toLocalDate();

        // 1. Экскурсия должна проходить в период работы выставки
        if (exhibition.getStartDate() != null && date.isBefore(exhibition.getStartDate())
                || exhibition.getEndDate() != null && date.isAfter(exhibition.getEndDate())) {
            throw new ScheduleConflictException("date",
                    "Выставка «" + exhibition.getName() + "» проходит с "
                            + format(exhibition.getStartDate()) + " по " + format(exhibition.getEndDate()));
        }

        // 2. Новую экскурсию нельзя планировать в прошлом (при редактировании не проверяется)
        if (isNew && dateTime.isBefore(LocalDateTime.now())) {
            throw new ScheduleConflictException("date", "Нельзя планировать экскурсию на прошедшее время");
        }

        // 3. Гид не должен вести другую экскурсию в это же время
        Long selfId = isNew ? NO_EXCURSION : form.getId();
        if (excursionRepository.existsByGuideIdAndDateTimeAndIdNot(guide.getId(), dateTime, selfId)) {
            throw new ScheduleConflictException("guideId", busyMessage(guide, dateTime));
        }
    }

    private static String busyMessage(Guide guide, LocalDateTime dateTime) {
        return "Гид " + guide.getFullName() + " уже занят " + dateTime.format(DATE_TIME_FMT)
                + ". Выберите другого гида или другое время";
    }

    private static String format(LocalDate date) {
        return date == null ? "—" : date.format(DATE_FMT);
    }

    private static long excludeId(Long id) {
        return id == null ? NO_EXCURSION : id;
    }
}
