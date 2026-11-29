package com.example.museum.web;

import com.example.museum.dto.ExhibitionForm;
import com.example.museum.exception.BusinessRuleException;
import com.example.museum.exception.DeletionBlockedException;
import com.example.museum.model.Exhibition;
import com.example.museum.service.ExhibitionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Справочник «Выставки»: список, просмотр, добавление, изменение, удаление. */
@Controller
@RequestMapping("/exhibitions")
public class ExhibitionController {

    private final ExhibitionService exhibitionService;

    public ExhibitionController(ExhibitionService exhibitionService) {
        this.exhibitionService = exhibitionService;
    }

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "exhibitions";
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("exhibitions", exhibitionService.findAll());
        return "exhibitions/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Exhibition exhibition = exhibitionService.getById(id);
        model.addAttribute("exhibition", exhibition);
        model.addAttribute("excursionCount", exhibitionService.countExcursions(id));
        return "exhibitions/view";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new ExhibitionForm());
        return "exhibitions/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", exhibitionService.getFormById(id));
        return "exhibitions/form";
    }

    /** Создание или обновление (определяется скрытым полем id). */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") ExhibitionForm form,
                       BindingResult bindingResult,
                       RedirectAttributes redirectAttributes) {
        boolean isNew = form.getId() == null;

        if (!bindingResult.hasErrors()) {
            try {
                Exhibition saved = exhibitionService.save(form);
                redirectAttributes.addFlashAttribute("success",
                        isNew ? "Выставка добавлена" : "Изменения сохранены");
                return "redirect:/exhibitions/" + saved.getId();
            } catch (BusinessRuleException ex) {
                bindingResult.rejectValue(ex.getField(), "rule", ex.getMessage());
            }
        }
        return "exhibitions/form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            exhibitionService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Выставка удалена");
        } catch (DeletionBlockedException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/exhibitions";
    }
}
