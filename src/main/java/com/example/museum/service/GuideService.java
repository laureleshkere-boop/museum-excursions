package com.example.museum.service;

import com.example.museum.dto.GuideForm;
import com.example.museum.exception.DeletionBlockedException;
import com.example.museum.exception.ResourceNotFoundException;
import com.example.museum.model.Guide;
import com.example.museum.repository.ExcursionRepository;
import com.example.museum.repository.GuideRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GuideService {

    private final GuideRepository guideRepository;
    private final ExcursionRepository excursionRepository;

    public GuideService(GuideRepository guideRepository, ExcursionRepository excursionRepository) {
        this.guideRepository = guideRepository;
        this.excursionRepository = excursionRepository;
    }

    @Transactional(readOnly = true)
    public List<Guide> findAll() {
        return guideRepository.findAllByOrderByLastNameAscFirstNameAsc();
    }

    @Transactional(readOnly = true)
    public Guide getById(Long id) {
        return guideRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Гид с id=" + id + " не найден"));
    }

    @Transactional(readOnly = true)
    public GuideForm getFormById(Long id) {
        Guide g = getById(id);
        GuideForm form = new GuideForm();
        form.setId(g.getId());
        form.setLastName(g.getLastName());
        form.setFirstName(g.getFirstName());
        form.setSpecialization(g.getSpecialization());
        form.setContactInfo(g.getContactInfo());
        return form;
    }

    /** Сколько экскурсий ведёт гид. */
    @Transactional(readOnly = true)
    public long countExcursions(Long id) {
        return excursionRepository.countByGuideId(id);
    }

    /** Создание (id == null) или обновление гида. */
    @Transactional
    public Guide save(GuideForm form) {
        Guide guide = form.getId() == null ? new Guide() : getById(form.getId());
        guide.setLastName(form.getLastName().trim());
        guide.setFirstName(form.getFirstName().trim());
        guide.setSpecialization(blankToNull(form.getSpecialization()));
        guide.setContactInfo(blankToNull(form.getContactInfo()));
        return guideRepository.save(guide);
    }

    @Transactional
    public void delete(Long id) {
        Guide guide = getById(id);
        long count = excursionRepository.countByGuideId(id);
        if (count > 0) {
            throw new DeletionBlockedException("Нельзя удалить гида " + guide.getFullName()
                    + ": за ним закреплено экскурсий — " + count
                    + ". Сначала удалите эти экскурсии или назначьте другого гида.");
        }
        guideRepository.delete(guide);
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
