package com.example.museum.service;

import com.example.museum.dto.ExhibitionForm;
import com.example.museum.exception.BusinessRuleException;
import com.example.museum.exception.DeletionBlockedException;
import com.example.museum.exception.ResourceNotFoundException;
import com.example.museum.model.Exhibition;
import com.example.museum.repository.ExcursionRepository;
import com.example.museum.repository.ExhibitionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ExhibitionService {

    private final ExhibitionRepository exhibitionRepository;
    private final ExcursionRepository excursionRepository;

    public ExhibitionService(ExhibitionRepository exhibitionRepository,
                             ExcursionRepository excursionRepository) {
        this.exhibitionRepository = exhibitionRepository;
        this.excursionRepository = excursionRepository;
    }

    @Transactional(readOnly = true)
    public List<Exhibition> findAll() {
        return exhibitionRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Exhibition getById(Long id) {
        return exhibitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Выставка с id=" + id + " не найдена"));
    }

    @Transactional(readOnly = true)
    public ExhibitionForm getFormById(Long id) {
        Exhibition e = getById(id);
        ExhibitionForm form = new ExhibitionForm();
        form.setId(e.getId());
        form.setName(e.getName());
        form.setTheme(e.getTheme());
        form.setPlace(e.getPlace());
        form.setStartDate(e.getStartDate());
        form.setEndDate(e.getEndDate());
        return form;
    }

    /** Сколько экскурсий проводится по выставке. */
    @Transactional(readOnly = true)
    public long countExcursions(Long id) {
        return excursionRepository.countByExhibitionId(id);
    }

    /** Создание (id == null) или обновление выставки с проверкой правил. */
    @Transactional
    public Exhibition save(ExhibitionForm form) {
        boolean isNew = form.getId() == null;
        LocalDate start = form.getStartDate();
        LocalDate end = form.getEndDate();

        if (end.isBefore(start)) {
            throw new BusinessRuleException("endDate", "Дата окончания не может быть раньше даты начала");
        }

        Exhibition exhibition;
        if (isNew) {
            exhibition = new Exhibition();
        } else {
            exhibition = getById(form.getId());
            checkExistingExcursions(exhibition.getId(), start, end);
        }

        exhibition.setName(form.getName().trim());
        exhibition.setTheme(blankToNull(form.getTheme()));
        exhibition.setPlace(blankToNull(form.getPlace()));
        exhibition.setStartDate(start);
        exhibition.setEndDate(end);
        return exhibitionRepository.save(exhibition);
    }

    @Transactional
    public void delete(Long id) {
        Exhibition exhibition = getById(id);
        long count = excursionRepository.countByExhibitionId(id);
        if (count > 0) {
            throw new DeletionBlockedException("Нельзя удалить выставку «" + exhibition.getName()
                    + "»: по ней запланировано экскурсий — " + count
                    + ". Сначала удалите эти экскурсии или перенесите их на другую выставку.");
        }
        exhibitionRepository.delete(exhibition);
    }

    /** Новый период выставки не должен исключать уже запланированные экскурсии. */
    private void checkExistingExcursions(Long exhibitionId, LocalDate start, LocalDate end) {
        long before = excursionRepository.countByExhibitionIdAndDateTimeBefore(exhibitionId, start.atStartOfDay());
        if (before > 0) {
            throw new BusinessRuleException("startDate",
                    "Есть запланированные экскурсии раньше этой даты (" + before + " шт.). "
                            + "Выберите более раннюю дату начала или измените эти экскурсии");
        }
        long after = excursionRepository.countByExhibitionIdAndDateTimeGreaterThanEqual(
                exhibitionId, end.plusDays(1).atStartOfDay());
        if (after > 0) {
            throw new BusinessRuleException("endDate",
                    "Есть запланированные экскурсии позже этой даты (" + after + " шт.). "
                            + "Выберите более позднюю дату окончания или измените эти экскурсии");
        }
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
