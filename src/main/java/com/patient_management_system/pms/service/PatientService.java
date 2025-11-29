package com.patient_management_system.pms.service;

import com.patient_management_system.pms.dto.PatientRequestDto;
import com.patient_management_system.pms.dto.PatientResponseDto;
import com.patient_management_system.pms.entity.Gender;
import com.patient_management_system.pms.entity.Patient;
import com.patient_management_system.pms.exceptions.EmailAlreadyExistsException;
import com.patient_management_system.pms.exceptions.PatientNotFoundException;
import com.patient_management_system.pms.grpc.BillingServiceGrpcClient;
import com.patient_management_system.pms.kafka.KafkaProducer;
import com.patient_management_system.pms.mapper.PatientMapper;
import com.patient_management_system.pms.repository.PatientRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final BillingServiceGrpcClient billingServiceGrpcClient;
    private final KafkaProducer kafkaProducer;

    public PatientService(PatientRepository patientRepository, BillingServiceGrpcClient billingServiceGrpcClient, KafkaProducer kafkaProducer) {
        this.patientRepository = patientRepository;
        this.billingServiceGrpcClient = billingServiceGrpcClient;
        this.kafkaProducer = kafkaProducer;
    }

    public List<PatientResponseDto> getAllPatients() {
        List<Patient> patients = patientRepository.findAll();
        List<PatientResponseDto> patientResponseDtos = patients.stream().map(PatientMapper::toDto).toList();
        return patientResponseDtos;
    }

    public PatientResponseDto createPatient(PatientRequestDto patientRequestDto) {
        if (patientRepository.existsByEmail(patientRequestDto.getEmail())){
            throw new EmailAlreadyExistsException("A patient with this email already exists :" + patientRequestDto.getEmail());
        }


        Patient patient = patientRepository.save(
                PatientMapper.toEntity(patientRequestDto)
        );

        String token = null;
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof UsernamePasswordAuthenticationToken){
            token = (String) ((UsernamePasswordAuthenticationToken) auth).getCredentials();
        }

        billingServiceGrpcClient.createBillingAccount(patient.getId().toString(), patient.getName(), patient.getEmail(), token);

        kafkaProducer.sendEvent(patient);

        return PatientMapper.toDto(patient);
    }

    public PatientResponseDto updatePatient(UUID id, PatientRequestDto patientRequestDto) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException("Patient not found with ID :" + id));
        if (patientRepository.existsByEmailAndIdNot(patientRequestDto.getEmail(), id)){
            throw new EmailAlreadyExistsException("A patient with this email already exists :" + patientRequestDto.getEmail());
        }
        patient.updateName(patientRequestDto.getName());
        patient.updateAddress(patientRequestDto.getAddress());
        patient.updateEmail(patientRequestDto.getEmail());
        patient.updateGender(Gender.valueOf(patientRequestDto.getGender()));
        patient.updateBirthDate(LocalDate.parse(patientRequestDto.getDateBirth()));
        Patient updatedPatient = patientRepository.save(patient);
        return PatientMapper.toDto(updatedPatient);
    }
    public void deletePatient(UUID id) {
        patientRepository.deleteById(id);
    }
    public PatientResponseDto getPatientById(UUID id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException("Patient not found with ID :" + id));
        return PatientMapper.toDto(patient);
    }
}
