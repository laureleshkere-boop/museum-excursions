package com.example.museum.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

/**
 * Экскурсия: запись расписания. Привязана к одной выставке и ведётся одним гидом.
 * Ограничение уникальности — страховка на уровне БД: один гид не может вести
 * две экскурсии в один и тот же момент времени.
 */
@Entity
@Table(name = "excursions",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_excursion_guide_datetime",
                columnNames = {"guide_id", "date_time"}))
public class Excursion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String topic;

    @Column(name = "date_time", nullable = false)
    private LocalDateTime dateTime;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exhibition_id", nullable = false)
    private Exhibition exhibition;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "guide_id", nullable = false)
    private Guide guide;

    /** Нужен JPA; публичный, потому что сервис создаёт пустую экскурсию и заполняет её из формы. */
    public Excursion() {
    }

    public Excursion(String topic, LocalDateTime dateTime, Exhibition exhibition, Guide guide) {
        this.topic = topic;
        this.dateTime = dateTime;
        this.exhibition = exhibition;
        this.guide = guide;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    public Exhibition getExhibition() { return exhibition; }
    public void setExhibition(Exhibition exhibition) { this.exhibition = exhibition; }

    public Guide getGuide() { return guide; }
    public void setGuide(Guide guide) { this.guide = guide; }
}
