package com.healthtwinai.service;

import com.healthtwinai.client.MlServiceClient;
import com.healthtwinai.dto.DiabetesPredictionRequestDto;
import com.healthtwinai.dto.HeartPredictionRequestDto;
import com.healthtwinai.dto.PredictionResponseDto;
import com.healthtwinai.entity.PredictionRecord;
import com.healthtwinai.exception.MlServiceException;
import com.healthtwinai.repository.PredictionRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PredictionServiceTest {

    private MlServiceClient mlServiceClient;
    private PredictionRecordRepository predictionRecordRepository;
    private DigitalTwinService digitalTwinService;
    private PredictionService predictionService;

    @BeforeEach
    void setUp() {
        mlServiceClient = mock(MlServiceClient.class);
        predictionRecordRepository = mock(PredictionRecordRepository.class);
        digitalTwinService = mock(DigitalTwinService.class);
        predictionService = new PredictionService(
                mlServiceClient, predictionRecordRepository, digitalTwinService
        );
        when(predictionRecordRepository.save(any(PredictionRecord.class))).thenAnswer(invocation -> {
            PredictionRecord record = invocation.getArgument(0);
            record.setId("prediction-1");
            return record;
        });
    }

    @Test
    void diabetesPredictionReturnsPersistenceTimestamp() {
        when(mlServiceClient.predictDiabetes(any())).thenReturn(new PredictionResponseDto());

        PredictionResponseDto response = predictionService.predictDiabetes(
                "patient-1", new DiabetesPredictionRequestDto()
        );

        assertNotNull(response.getCreatedAt());
        assertEquals("prediction-1", response.getId());
        verify(predictionRecordRepository).save(any(PredictionRecord.class));
        verify(digitalTwinService).updateTwinFromPrediction("patient-1", "DIABETES", null, null);
    }

    @Test
    void heartPredictionReturnsPersistenceTimestamp() {
        when(mlServiceClient.predictHeartDisease(any())).thenReturn(new PredictionResponseDto());

        PredictionResponseDto response = predictionService.predictHeartDisease(
                "patient-1", new HeartPredictionRequestDto()
        );

        assertNotNull(response.getCreatedAt());
        assertEquals("prediction-1", response.getId());
        verify(predictionRecordRepository).save(any(PredictionRecord.class));
        verify(digitalTwinService).updateTwinFromPrediction("patient-1", "HEART_DISEASE", null, null);
    }

    @Test
    void failedMlPredictionIsNotPersistedOrAppliedToTwin() {
        when(mlServiceClient.predictDiabetes(any()))
                .thenThrow(new MlServiceException("internal transport details", new RuntimeException()));

        assertThrows(MlServiceException.class,
                () -> predictionService.predictDiabetes("patient-1", new DiabetesPredictionRequestDto()));

        verifyNoInteractions(predictionRecordRepository, digitalTwinService);
    }
}
