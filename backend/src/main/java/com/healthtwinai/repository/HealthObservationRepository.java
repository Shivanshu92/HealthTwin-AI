package com.healthtwinai.repository;

import com.healthtwinai.entity.HealthObservation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthObservationRepository extends MongoRepository<HealthObservation, String> {
    List<HealthObservation> findByPatientIdOrderByRecordedAtDesc(String patientId);
    List<HealthObservation> findByPatientIdOrderByRecordedAtAsc(String patientId);
    long countByPatientId(String patientId);
}
