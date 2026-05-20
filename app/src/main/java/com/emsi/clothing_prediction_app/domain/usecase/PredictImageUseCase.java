package com.emsi.clothing_prediction_app.domain.usecase;

import com.emsi.clothing_prediction_app.data.repository.PredictionRepository;
import com.emsi.clothing_prediction_app.domain.model.Prediction;
import com.emsi.clothing_prediction_app.utils.Result;

import java.io.File;

public class PredictImageUseCase {

    private final PredictionRepository repository;

    public PredictImageUseCase(PredictionRepository repository) {
        this.repository = repository;
    }

    public Result<Prediction> execute(File imageFile) {
        if (imageFile == null || !imageFile.exists()) {
            return new Result.Error<>("Invalid image file provided.");
        }
        return repository.predictImage(imageFile);
    }
}
