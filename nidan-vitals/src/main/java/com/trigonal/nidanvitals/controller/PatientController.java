package com.trigonal.nidanvitals.controller;

import com.trigonal.nidanvitals.model.Patient;
import com.trigonal.nidanvitals.service.PatientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class PatientController {

    private final PatientService service;

    public PatientController(PatientService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String dashboard(@RequestParam(required = false) String search,
                            @RequestParam(required = false) String filter,
                            Model model) {

        List<Patient> patients;

        
        if (search != null && !search.isBlank()) {
            try {
                Long patientId = Long.parseLong(search);
                patients = service.searchByPatientId(patientId);
            } catch (NumberFormatException e) {
              
                patients = List.of();
                model.addAttribute("error", "Patient ID must be a number");
            }

       
        } else if (filter != null && !filter.equalsIgnoreCase("All")) {
            patients = service.filterByBmiCategory(filter);

      
        } else {
            patients = service.getAllPatients();
        }

        model.addAttribute("patients", patients);
        return "index";
    }

    @GetMapping("/add")
    public String addPatientForm(Model model) {
        model.addAttribute("patient", new Patient());
        return "addPatient";
    }

    @PostMapping("/add")
    public String savePatient(@ModelAttribute Patient patient) {
        service.savePatient(patient);
        return "redirect:/";
    }
}
