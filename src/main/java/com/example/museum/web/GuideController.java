package com.example.museum.web;

import com.example.museum.dto.GuideForm;
import com.example.museum.exception.DeletionBlockedException;
import com.example.museum.model.Guide;
import com.example.museum.service.GuideService;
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

/** Справочник «Гиды»: список, просмотр, добавление, изменение, удаление. */
@Controller
@RequestMapping("/guides")
public class GuideController {

    private final GuideService guideService;

    public GuideController(GuideService guideService) {
        this.guideService = guideService;
    }

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "guides";
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("guides", guideService.findAll());
        return "guides/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Guide guide = guideService.getById(id);
        model.addAttribute("guide", guide);
        model.addAttribute("excursionCount", guideService.countExcursions(id));
        return "guides/view";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new GuideForm());
        return "guides/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", guideService.getFormById(id));
        return "guides/form";
    }

    /** Создание или обновление (определяется скрытым полем id). */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") GuideForm form,
                       BindingResult bindingResult,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "guides/form";
        }
        boolean isNew = form.getId() == null;
        Guide saved = guideService.save(form);
        redirectAttributes.addFlashAttribute("success", isNew ? "Гид добавлен" : "Изменения сохранены");
        return "redirect:/guides/" + saved.getId();
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            guideService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Гид удалён");
        } catch (DeletionBlockedException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/guides";
    }
}
