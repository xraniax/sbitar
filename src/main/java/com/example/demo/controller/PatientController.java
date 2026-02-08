package com.example.demo.controller;


import com.example.demo.dto.ApiResponse;
import com.example.demo.entity.Patient;
import com.example.demo.repository.PatientRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    @Autowired
    private PatientRepository patientRepository;

    // GET all patients
    @GetMapping
    public ResponseEntity<?> getAllPatients() {
        List<Patient> patients = patientRepository.findAll();
        if (patients.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(new ApiResponse("No patients found."));
        }
        return ResponseEntity.ok(patients);
    }


    // GET a single patient by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getPatientById(@PathVariable Long id) {
        return patientRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse("Patient with id " + id + " not found.")));
    }


    // POST create a new patient
    @PostMapping
    public ResponseEntity<?> createPatient(@RequestBody Patient patient) {
        if (patient.getNom() == null || patient.getEmail() == null) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse("Patient name and email are required."));
        }
        Patient saved = patientRepository.save(patient);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }


    // PUT update existing patient
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePatient(@PathVariable Long id, @RequestBody Patient patient) {
        Optional<Patient> optionalPatient = patientRepository.findById(id);
        if (optionalPatient.isPresent()) {
            Patient existing = optionalPatient.get();
            existing.setNom(patient.getNom());
            existing.setPrenom(patient.getPrenom());
            existing.setEmail(patient.getEmail());
            existing.setTelephone(patient.getTelephone());
            Patient updated = patientRepository.save(existing);
            return ResponseEntity.ok(updated);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Patient with id " + id + " not found."));
        }
    }


    // DELETE a patient
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deletePatient(@PathVariable Long id) {
        return patientRepository.findById(id).map(existing -> {
            patientRepository.delete(existing);
            return ResponseEntity.ok(new ApiResponse("Patient deleted successfully."));
        }).orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiResponse("Patient with id " + id + " not found.")));
    }






    
}
