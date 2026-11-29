package com.example.museum.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/** Гид. Один гид — много экскурсий. */
@Entity
@Table(name = "guides")
public class Guide {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String lastName;

    @Column(nullable = false, length = 80)
    private String firstName;

    @Column(length = 150)
    private String specialization;

    @Column(length = 150)
    private String contactInfo;

    @OneToMany(mappedBy = "guide")
    private List<Excursion> excursions = new ArrayList<>();

    /** Нужен JPA; публичный, потому что сервис создаёт пустого гида и заполняет его из формы. */
    public Guide() {
    }

    public Guide(String lastName, String firstName, String specialization, String contactInfo) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.specialization = specialization;
        this.contactInfo = contactInfo;
    }

    /** Отображаемое имя: «Фамилия Имя». */
    public String getFullName() {
        return lastName + " " + firstName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }

    public List<Excursion> getExcursions() { return excursions; }
    public void setExcursions(List<Excursion> excursions) { this.excursions = excursions; }
}
