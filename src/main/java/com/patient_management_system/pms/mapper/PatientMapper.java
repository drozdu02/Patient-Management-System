package com.patient_management_system.pms.mapper;

import com.patient_management_system.pms.dto.PatientRequestDto;
import com.patient_management_system.pms.dto.PatientResponseDto;
import com.patient_management_system.pms.entity.Patient;

import java.time.LocalDate;

public class PatientMapper {

    public static PatientResponseDto toDto(Patient patient) {
        PatientResponseDto patientResponseDto = new PatientResponseDto();
        patientResponseDto.setId(patient.getId().toString());
        patientResponseDto.setName(patient.getName());
        patientResponseDto.setSurname(patient.getSurname());
        patientResponseDto.setAddress(patient.getAddress());
        patientResponseDto.setBirthDate(patient.getBirthDate().toString());
        patientResponseDto.setGender(patient.getGender().toString());
        return patientResponseDto;
    }

    public static Patient toEntity(PatientRequestDto patientRequestDto) {
        Patient patient = new Patient();
        patient.updateName(patientRequestDto.getName());
        patient.updateSurname(patientRequestDto.getSurname());
        patient.updateAddress(patientRequestDto.getAddress());
        patient.updateEmail(patientRequestDto.getEmail());
        patient.updateBirthDate(LocalDate.parse(patientRequestDto.getDateBirth()));
        return patient;
    }
}
