package com.example.demo.repository;


import com.example.demo.entity.OperationMedicale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OperationMedicaleRepository extends JpaRepository<OperationMedicale, Long> {
    List<OperationMedicale> findByTypeOperation(String typeOperation);
    List<OperationMedicale> findByChirurgien(String chirurgien);
    List<OperationMedicale> findByPatientId(Long patientId);
}
