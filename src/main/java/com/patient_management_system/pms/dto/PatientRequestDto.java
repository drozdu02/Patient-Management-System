package com.patient_management_system.pms.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PatientRequestDto {

    @NotBlank(message = "Name is required")
    @Size(min = 1, max = 100, message = "Name has to be between 1 and 100 characters")
    private String name;

    @NotBlank(message = "Name is required")
    @Size(min = 1, max = 100, message = "Name has to be between 1 and 100 characters")
    private String surname;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "Date of birth is required")
    private String birthDate;

    @NotBlank(message = "Gender is required")
    private String gender;

    public @NotBlank(message = "Name is required") @Size(min = 1, max = 100, message = "Name has to be between 1 and 100 characters") String getName() {
        return name;
    }

    public void setName(@NotBlank(message = "Name is required") @Size(min = 1, max = 100, message = "Name has to be between 1 and 100 characters") String name) {
        this.name = name;
    }

    public @NotBlank(message = "Name is required") @Size(min = 1, max = 100, message = "Name has to be between 1 and 100 characters") String getSurname() {
        return surname;
    }

    public void setSurname(@NotBlank(message = "Name is required") @Size(min = 1, max = 100, message = "Name has to be between 1 and 100 characters") String name) {
        this.surname = surname;
    }

    public @NotBlank(message = "Email is required") @Email(message = "Email should be valid") String getEmail() {
        return email;
    }

    public void setEmail(@NotBlank(message = "Email is required") @Email(message = "Email should be valid") String email) {
        this.email = email;
    }

    public @NotBlank(message = "Address is required") String getAddress() {
        return address;
    }

    public void setAddress(@NotBlank(message = "Address is required") String address) {
        this.address = address;
    }

    public @NotBlank(message = "Date of birth is required") String getDateBirth() {
        return birthDate;
    }

    public void setDateBirth(@NotBlank(message = "Date of birth is required") String dateBirth) {
        this.birthDate = dateBirth;
    }

    public @NotBlank(message = "Gender is required") String getGender() {
        return gender;
    }

    public void setGender(@NotBlank(message = "Gender is required") String gender) {
        this.gender = gender;
    }
}
