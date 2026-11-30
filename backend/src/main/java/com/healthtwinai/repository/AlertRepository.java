package com.healthtwinai.repository;

import com.healthtwinai.entity.Alert;
import com.healthtwinai.entity.AlertSeverity;
import com.healthtwinai.entity.AlertStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRepository extends MongoRepository<Alert, String> {
    List<Alert> findByPatientIdOrderByCreatedAtDesc(String patientId);
    List<Alert> findByPatientIdAndStatusOrderByCreatedAtDesc(String patientId, AlertStatus status);
    long countByPatientIdAndStatus(String patientId, AlertStatus status);
    long countByPatientIdAndStatusAndSeverity(String patientId, AlertStatus status, AlertSeverity severity);
    long countByStatus(AlertStatus status);
}
