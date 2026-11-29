package com.example.museum.web;

import com.example.museum.dto.ExcursionForm;
import com.example.museum.exception.ScheduleConflictException;
import com.example.museum.model.Excursion;
import com.example.museum.model.Guide;
import com.example.museum.service.ExcursionService;
import com.example.museum.service.ExhibitionService;
import com.example.museum.service.GuideService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/excursions")
public class ExcursionController {

    private final ExcursionService excursionService;
    private final ExhibitionService exhibitionService;
    private final GuideService guideService;

    public ExcursionController(ExcursionService excursionService,
                               ExhibitionService exhibitionService,
                               GuideService guideService) {
        this.excursionService = excursionService;
        this.exhibitionService = exhibitionService;
        this.guideService = guideService;
    }

    /** Подсвечивает раздел «Расписание» в верхнем меню. */
    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "excursions";
    }

    /** Список экскурсий (аналог формы Ф2) с фильтрами по выставке, гиду и периоду дат. */
    @GetMapping
    public String list(@RequestParam(required = false) Long exhibitionId,
                       @RequestParam(required = false) Long guideId,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       Model model) {
        model.addAttribute("excursions", excursionService.search(exhibitionId, guideId, from, to));
        model.addAttribute("exhibitions", exhibitionService.findAll());
        model.addAttribute("guides", guideService.findAll());
        // текущие значения фильтров, чтобы форма их не сбрасывала
        model.addAttribute("exhibitionId", exhibitionId);
        model.addAttribute("guideId", guideId);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "excursions/list";
    }

    /** Просмотр одной экскурсии вместе с выставкой и гидом. */
    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        model.addAttribute("excursion", excursionService.getById(id));
        return "excursions/view";
    }

    /** Пустая форма планирования (аналог формы Ф3). */
    @GetMapping("/new")
    public String newForm(Model model) {
        ExcursionForm form = new ExcursionForm();
        model.addAttribute("form", form);
        addFormData(model, form);
        return "excursions/form";
    }

    /** Форма редактирования существующей экскурсии. */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        ExcursionForm form = excursionService.getFormById(id);
        model.addAttribute("form", form);
        addFormData(model, form);
        return "excursions/form";
    }

    /** Сохранение: создание или обновление (определяется скрытым полем id). */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") ExcursionForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        boolean isNew = form.getId() == null;

        if (!bindingResult.hasErrors()) {
            try {
                Excursion saved = excursionService.save(form);
                redirectAttributes.addFlashAttribute("success",
                        isNew ? "Экскурсия запланирована" : "Изменения сохранены");
                return "redirect:/excursions/" + saved.getId();
            } catch (ScheduleConflictException ex) {
                // ошибка бизнес-правила показывается рядом с нужным полем формы
                bindingResult.rejectValue(ex.getField(), "schedule.rule", ex.getMessage());
            }
        }

        addFormData(model, form);
        return "excursions/form";
    }

    /** Удаление через POST (HTML-формы не умеют DELETE). */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        excursionService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Экскурсия удалена");
        return "redirect:/excursions";
    }

    /**
     * Данные для выпадающих списков формы. Если дата и время уже заданы, показываем только
     * свободных гидов (плюс выбранного, если он занят — чтобы сообщение об ошибке было понятно).
     */
    private void addFormData(Model model, ExcursionForm form) {
        model.addAttribute("exhibitions", exhibitionService.findAll());

        List<Guide> guides;
        Guide busySelected = null;
        if (form.getDate() != null && form.getTime() != null) {
            LocalDateTime dateTime = LocalDateTime.of(form.getDate(), form.getTime());
            guides = excursionService.findFreeGuides(dateTime, form.getId());
            if (form.getGuideId() != null && guides.stream().noneMatch(g -> g.getId().equals(form.getGuideId()))) {
                busySelected = guideService.findAll().stream()
                        .filter(g -> g.getId().equals(form.getGuideId()))
                        .findFirst().orElse(null);
            }
            model.addAttribute("guidesFiltered", true);
        } else {
            guides = guideService.findAll();
            model.addAttribute("guidesFiltered", false);
        }
        model.addAttribute("guides", guides);
        model.addAttribute("busySelected", busySelected);
    }
}
