package com.healthtwinai.client;

import com.healthtwinai.dto.DiabetesPredictionRequestDto;
import com.healthtwinai.dto.HeartPredictionRequestDto;
import com.healthtwinai.dto.PredictionResponseDto;
import com.healthtwinai.exception.MlServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class MlServiceClient {

    private static final Logger log = LoggerFactory.getLogger(MlServiceClient.class);
    private final RestClient mlRestClient;

    public MlServiceClient(RestClient mlRestClient) {
        this.mlRestClient = mlRestClient;
    }

    public Map<String, Object> checkHealth() {
        try {
            return mlRestClient.get()
                    .uri("/health")
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(Map.class);
        } catch (Exception e) {
            log.error("Failed to connect to ML Microservice: {}", e.getMessage());
            throw new MlServiceException("ML Microservice is unreachable at configured endpoint", e);
        }
    }

    public Map<String, Object> getModelInfo() {
        try {
            return mlRestClient.get()
                    .uri("/model-info")
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(Map.class);
        } catch (Exception e) {
            log.error("Failed to retrieve ML model info: {}", e.getMessage());
            throw new MlServiceException("Unable to load ML model metadata: " + e.getMessage(), e);
        }
    }

    public PredictionResponseDto predictDiabetes(DiabetesPredictionRequestDto request) {
        try {
            return mlRestClient.post()
                    .uri("/predict/diabetes")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(PredictionResponseDto.class);
        } catch (Exception e) {
            log.error("Error calling /predict/diabetes: {}", e.getMessage());  
            throw new MlServiceException("Failed to obtain diabetes prediction from ML microservice: " + e.getMessage(), e);
        }
    }

    public PredictionResponseDto predictHeartDisease(HeartPredictionRequestDto request) {
        try {
            return mlRestClient.post()
                    .uri("/predict/heart-disease")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(PredictionResponseDto.class);
        } catch (Exception e) {
            log.error("Error calling /predict/heart-disease: {}", e.getMessage());
            throw new MlServiceException("Failed to obtain heart disease prediction from ML microservice: " + e.getMessage(), e);
        }
    }
}
