package com.example.museum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Объект-оболочка формы «Гид». */
public class GuideForm {

    /** null — создание нового гида, иначе — редактирование. */
    private Long id;

    @NotBlank(message = "Укажите фамилию")
    @Size(max = 80, message = "Фамилия не должна быть длиннее 80 символов")
    private String lastName;

    @NotBlank(message = "Укажите имя")
    @Size(max = 80, message = "Имя не должно быть длиннее 80 символов")
    private String firstName;

    @Size(max = 150, message = "Специализация не должна быть длиннее 150 символов")
    private String specialization;

    @Size(max = 150, message = "Контакты не должны быть длиннее 150 символов")
    private String contactInfo;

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
}
