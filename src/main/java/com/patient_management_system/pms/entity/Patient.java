package com.patient_management_system.pms.entity;

import jakarta.annotation.Nonnull;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Getter
public class Patient {
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
            name = "UUID",
            strategy = "org.hibernate.id.UUIDGenerator"
    )
    private UUID id;

    @NotNull
    private String name;

    @NotNull
    private String surname;

    @Email
    @NotNull
    @Column(unique = true)
    private String email;

    @NotNull
    private String address;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @NotNull
    private LocalDate birthDate;

    @NotNull
    private LocalDate registrationDate;

    @PrePersist
    protected void onCreate() {
        registrationDate = LocalDate.now();
    }

    public void updateName(String name) {
        this.name = name;
    }
    public void updateSurname(String surname) {
        this.surname = surname;
    }
    public void updateEmail(String email) {
        this.email = email;
    }
    public void updateAddress(String address) {
        this.address = address;
    }
    public void updateGender(Gender gender) {
        this.gender = gender;
    }
    public void updateBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }





}
