package com.example.museum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Объект-оболочка формы «Выставка». */
public class ExhibitionForm {

    /** null — создание новой выставки, иначе — редактирование. */
    private Long id;

    @NotBlank(message = "Укажите название выставки")
    @Size(max = 150, message = "Название не должно быть длиннее 150 символов")
    private String name;

    @Size(max = 200, message = "Тема не должна быть длиннее 200 символов")
    private String theme;

    @Size(max = 150, message = "Место не должно быть длиннее 150 символов")
    private String place;

    @NotNull(message = "Укажите дату начала")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotNull(message = "Укажите дату окончания")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public String getPlace() { return place; }
    public void setPlace(String place) { this.place = place; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
}
