package com.trigonal.nidanvitals.service;

import org.springframework.stereotype.Service;
import com.trigonal.nidanvitals.model.Patient;
import com.trigonal.nidanvitals.repository.PatientRepository;

import java.util.List;

@Service
public class PatientService {

    private final PatientRepository repo;

    public PatientService(PatientRepository repo) {
        this.repo = repo;
    }

    // Get all patients
    public List<Patient> getAllPatients() {
        return repo.findAll();
    }

   
    public List<Patient> searchByPatientId(Long patientId) {
        return repo.findById(patientId)
                   .map(List::of)
                   .orElse(List.of());
    }

  
    public List<Patient> filterByBmiCategory(String category) {
        return repo.findByBmiCategory(category);
    }

    // Save patient with BMI calculation
    public Patient savePatient(Patient patient) {

        double heightM = patient.getHeightCm() / 100.0;
        double bmi = patient.getWeightKg() / (heightM * heightM);

        bmi = Math.round(bmi * 10.0) / 10.0; 
        patient.setBmi(bmi);

        if (bmi < 18.5) patient.setBmiCategory("Underweight");
        else if (bmi < 25) patient.setBmiCategory("Normal");
        else if (bmi < 30) patient.setBmiCategory("Overweight");
        else patient.setBmiCategory("Obese");

        return repo.save(patient);
    }
}
