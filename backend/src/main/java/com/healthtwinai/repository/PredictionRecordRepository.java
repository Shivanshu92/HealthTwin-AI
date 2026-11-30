package com.healthtwinai.repository;

import com.healthtwinai.entity.PredictionRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PredictionRecordRepository extends MongoRepository<PredictionRecord, String> {
    List<PredictionRecord> findByPatientIdOrderByCreatedAtDesc(String patientId);
}
