package com.patient_management_system.pms.repository;

import com.patient_management_system.pms.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PatientRepository extends JpaRepository<Patient, UUID> {
    boolean existsByEmail (String email);
    boolean existsByEmailAndIdNot (String email, UUID id);
}
