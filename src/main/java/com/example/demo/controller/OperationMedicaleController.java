package com.example.demo.controller;

import com.example.demo.dto.ApiResponse;
import com.example.demo.entity.OperationMedicale;
import com.example.demo.entity.Patient;
import com.example.demo.repository.OperationMedicaleRepository;
import com.example.demo.repository.PatientRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/operations")
public class OperationMedicaleController {

    @Autowired
    private OperationMedicaleRepository operationsRepository;

    @Autowired
    private PatientRepository patientRepository;

    // GET all operations
    @GetMapping
    public ResponseEntity<List<OperationMedicale>> getAllOperations() {
        List<OperationMedicale> operations = operationsRepository.findAll();
        if (operations.isEmpty()) {
            return ResponseEntity.noContent().build(); // 204 No Content
        }
        return ResponseEntity.ok(operations); // 200 OK
    }

    // GET operation by ID
    @GetMapping("/{id}")
    public ResponseEntity<OperationMedicale> getOperationById(@PathVariable Long id) {
        return operationsRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build()); // 404 Not Found
    }

    // POST create operation
    @PostMapping
    public ResponseEntity<?> createOperation(@RequestBody OperationMedicale operation) {
        if (operation.getPatient() == null || operation.getPatient().getId() == null) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse("Patient information is missing."));
        }

        if (!patientRepository.existsById(operation.getPatient().getId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("Patient with id " + operation.getPatient().getId() + " not found."));
        }

        OperationMedicale saved = operationsRepository.save(operation);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(saved);
    }


    // PUT update operation
    @PutMapping("/{id}")
    public ResponseEntity<OperationMedicale> updateOperation(@PathVariable Long id, @RequestBody OperationMedicale operation) {
        Optional<OperationMedicale> optional = operationsRepository.findById(id);
        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build(); 
        }

        OperationMedicale existing = optional.get();
        existing.setTypeOperation(operation.getTypeOperation());
        existing.setDateOperation(operation.getDateOperation());
        existing.setChirurgien(operation.getChirurgien());
        existing.setAnesthesiste(operation.getAnesthesiste());
        existing.setCout(operation.getCout());

        if (operation.getPatient() != null && operation.getPatient().getId() != null) {
            if (!patientRepository.existsById(operation.getPatient().getId())) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // 404 Patient Not Found
            }
            existing.setPatient(operation.getPatient());
        }

        OperationMedicale updated = operationsRepository.save(existing);
        return ResponseEntity.ok(updated); // 200 OK
    }

    // DELETE operation
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteOperation(@PathVariable Long id) {
        return operationsRepository.findById(id).map(existing -> {
            operationsRepository.delete(existing);
            return ResponseEntity.ok(new ApiResponse("Operation deleted successfully."));
        }).orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiResponse("Operation with id " + id + " not found.")));
    }



}
