package com.emsi.clothing_prediction_app.domain.usecase;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.emsi.clothing_prediction_app.data.repository.PredictionRepository;
import com.emsi.clothing_prediction_app.domain.model.Prediction;
import com.emsi.clothing_prediction_app.utils.Result;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.File;

@RunWith(MockitoJUnitRunner.class)
public class PredictImageUseCaseTest {

    @Mock
    private PredictionRepository repository;

    @Mock
    private File mockFile;

    private PredictImageUseCase useCase;

    @Before
    public void setup() {
        useCase = new PredictImageUseCase(repository);
    }

    @Test
    public void execute_withNullFile_returnsError() {
        Result<Prediction> result = useCase.execute(null);
        assertTrue(result instanceof Result.Error);
        assertEquals("Invalid image file provided.", ((Result.Error<Prediction>) result).message);
    }

    @Test
    public void execute_withNonExistentFile_returnsError() {
        when(mockFile.exists()).thenReturn(false);
        Result<Prediction> result = useCase.execute(mockFile);
        assertTrue(result instanceof Result.Error);
        assertEquals("Invalid image file provided.", ((Result.Error<Prediction>) result).message);
    }

    @Test
    public void execute_withValidFile_returnsSuccessFromRepository() {
        when(mockFile.exists()).thenReturn(true);
        Prediction prediction = new Prediction("T-shirt", 98.5, "T-shirt", "White", "unisex", "casual", "Summer", "Cotton");
        when(repository.predictImage(mockFile)).thenReturn(new Result.Success<>(prediction));

        Result<Prediction> result = useCase.execute(mockFile);

        assertTrue(result instanceof Result.Success);
        assertEquals("T-shirt", ((Result.Success<Prediction>) result).data.getPrediction());
    }
}
