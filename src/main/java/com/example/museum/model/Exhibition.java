package com.example.museum.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Выставка. Одна выставка — много экскурсий. */
@Entity
@Table(name = "exhibitions")
public class Exhibition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 200)
    private String theme;

    @Column(length = 150)
    private String place;

    private LocalDate startDate;

    private LocalDate endDate;

    /** Обратная сторона связи; внешний ключ лежит в таблице excursion. */
    @OneToMany(mappedBy = "exhibition")
    private List<Excursion> excursions = new ArrayList<>();

    /** Нужен JPA; публичный, потому что сервис создаёт пустую выставку и заполняет её из формы. */
    public Exhibition() {
    }

    public Exhibition(String name, String theme, String place, LocalDate startDate, LocalDate endDate) {
        this.name = name;
        this.theme = theme;
        this.place = place;
        this.startDate = startDate;
        this.endDate = endDate;
    }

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

    public List<Excursion> getExcursions() { return excursions; }
    public void setExcursions(List<Excursion> excursions) { this.excursions = excursions; }
}
