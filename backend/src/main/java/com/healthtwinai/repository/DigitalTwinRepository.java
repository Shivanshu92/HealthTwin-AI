package com.healthtwinai.repository;

import com.healthtwinai.entity.DigitalTwin;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DigitalTwinRepository extends MongoRepository<DigitalTwin, String> {
    Optional<DigitalTwin> findByPatientId(String patientId);
}
