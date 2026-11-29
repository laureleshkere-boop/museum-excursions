package com.example.museum.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    /** Главная страница — расписание экскурсий. */
    @GetMapping("/")
    public String home() {
        return "redirect:/excursions";
    }
}
