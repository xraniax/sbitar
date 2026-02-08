package com.example.demo.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "operations_medicales")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OperationMedicale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String typeOperation;
    private LocalDate dateOperation;
    private Double cout;
    private String chirurgien;
    private String anesthesiste;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    @JsonBackReference  // fixes infinite recursion
    private Patient patient;

    public void setPatient(Patient p) {
        this.patient = p;
    }
}
