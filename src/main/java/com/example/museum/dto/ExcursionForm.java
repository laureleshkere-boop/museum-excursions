package com.example.museum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Объект-оболочка формы «Планирование экскурсии». Связанные сущности передаются
 * идентификаторами; дата и время вводятся отдельно, как на эскизе формы Ф3.
 */
public class ExcursionForm {

    /** null — создание новой экскурсии, иначе — редактирование. */
    private Long id;

    @NotBlank(message = "Укажите тему экскурсии")
    @Size(max = 200, message = "Тема не должна быть длиннее 200 символов")
    private String topic;

    @NotNull(message = "Выберите выставку")
    private Long exhibitionId;

    @NotNull(message = "Выберите гида")
    private Long guideId;

    @NotNull(message = "Укажите дату")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;

    @NotNull(message = "Укажите время")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime time;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public Long getExhibitionId() { return exhibitionId; }
    public void setExhibitionId(Long exhibitionId) { this.exhibitionId = exhibitionId; }

    public Long getGuideId() { return guideId; }
    public void setGuideId(Long guideId) { this.guideId = guideId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }
}
