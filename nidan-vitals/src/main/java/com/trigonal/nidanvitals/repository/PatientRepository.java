package com.trigonal.nidanvitals.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.trigonal.nidanvitals.model.Patient;

import java.util.List;

public interface PatientRepository extends JpaRepository<Patient, Long> {

   
    List<Patient> findByBmiCategory(String bmiCategory);

}
