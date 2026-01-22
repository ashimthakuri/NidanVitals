package com.trigonal.nidanvitals.controller;

import ca.uhn.fhir.context.FhirContext;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.Quantity;
import com.trigonal.nidanvitals.model.Patient;
import com.trigonal.nidanvitals.service.PatientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/fhir/observation")
public class FhirObservationController {

    private final PatientService service;
    private final FhirContext fhirContext = FhirContext.forR4();

    public FhirObservationController(PatientService service) {
        this.service = service;
    }

   
    @PostMapping
    public ResponseEntity<String> receiveObservation(@RequestBody String fhirJson) {
        try {
            Observation obs = fhirContext.newJsonParser()
                    .parseResource(Observation.class, fhirJson);

            
            String fhirReference = obs.getSubject().getReference();

            double heightCm = 0, weightKg = 0;
            int systolic = 0, diastolic = 0;

            for (Observation.ObservationComponentComponent comp : obs.getComponent()) {
                String code = comp.getCode().getCodingFirstRep().getCode();
                Quantity value = comp.getValueQuantity();

                switch (code) {
                    case "8302-2": heightCm = value.getValue().doubleValue(); break;
                    case "29463-7": weightKg = value.getValue().doubleValue(); break;
                    case "8480-6": systolic = value.getValue().intValue(); break;
                    case "8462-4": diastolic = value.getValue().intValue(); break;
                }
            }

            Patient patient = new Patient();
            patient.setFhirReference(fhirReference);
            patient.setHeightCm(heightCm);
            patient.setWeightKg(weightKg);
            patient.setSystolicBp(systolic);
            patient.setDiastolicBp(diastolic);

            service.savePatient(patient);

            return ResponseEntity.ok("FHIR Observation saved successfully");

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Invalid FHIR Observation: " + e.getMessage());
        }
    }

    
    @GetMapping
    public ResponseEntity<String> getObservations(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String filter) {

        List<Patient> patients;

       
        if (search != null && !search.isBlank()) {
            try {
                Long patientId = Long.parseLong(search);
                patients = service.searchByPatientId(patientId);
            } catch (NumberFormatException e) {
                patients = List.of(); // invalid ID
            }

        
        } else if (filter != null && !filter.equalsIgnoreCase("All")) {
            patients = service.filterByBmiCategory(filter);

       
        } else {
            patients = service.getAllPatients();
        }

        String bundle = patients.stream()
                .map(this::convertToFhir)
                .collect(Collectors.joining(",", "[", "]"));

        return ResponseEntity.ok(bundle);
    }

  
    private String convertToFhir(Patient p) {

        Observation obs = new Observation();
        obs.setStatus(Observation.ObservationStatus.FINAL);

        obs.getCode().addCoding()
                .setSystem("http://loinc.org")
                .setCode("85353-1")
                .setDisplay("Vital signs panel");

     
        obs.getSubject().setReference(p.getFhirReference());

       
        obs.addComponent()
                .getCode().addCoding()
                .setSystem("http://loinc.org")
                .setCode("8302-2")
                .setDisplay("Height");
        obs.getComponent().get(obs.getComponent().size() - 1)
                .setValue(new Quantity().setValue(p.getHeightCm()).setUnit("cm"));

      
        obs.addComponent()
                .getCode().addCoding()
                .setSystem("http://loinc.org")
                .setCode("29463-7")
                .setDisplay("Weight");
        obs.getComponent().get(obs.getComponent().size() - 1)
                .setValue(new Quantity().setValue(p.getWeightKg()).setUnit("kg"));

      
        obs.addComponent()
                .getCode().addCoding()
                .setSystem("http://loinc.org")
                .setCode("39156-5")
                .setDisplay("BMI");
        obs.getComponent().get(obs.getComponent().size() - 1)
                .setValue(new Quantity().setValue(p.getBmi()).setUnit("kg/m2"));

        
        obs.addComponent()
                .getCode().addCoding()
                .setSystem("http://loinc.org")
                .setCode("8480-6")
                .setDisplay("Systolic Blood Pressure");
        obs.getComponent().get(obs.getComponent().size() - 1)
                .setValue(new Quantity().setValue(p.getSystolicBp()).setUnit("mmHg"));

        
        obs.addComponent()
                .getCode().addCoding()
                .setSystem("http://loinc.org")
                .setCode("8462-4")
                .setDisplay("Diastolic Blood Pressure");
        obs.getComponent().get(obs.getComponent().size() - 1)
                .setValue(new Quantity().setValue(p.getDiastolicBp()).setUnit("mmHg"));

        return fhirContext.newJsonParser().encodeResourceToString(obs);
    }

}
