package com.emsi.clothing_prediction_app.ui.main;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.Observer;

import com.emsi.clothing_prediction_app.domain.model.Prediction;
import com.emsi.clothing_prediction_app.domain.usecase.PredictImageUseCase;
import com.emsi.clothing_prediction_app.utils.Result;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.File;

@RunWith(MockitoJUnitRunner.class)
public class MainViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantExecutorRule = new InstantTaskExecutorRule();

    @Mock
    private PredictImageUseCase useCase;

    @Mock
    private Observer<MainUiState> observer;

    private MainViewModel viewModel;

    @Before
    public void setup() {
        viewModel = new MainViewModel(useCase);
    }

    @Test
    public void analyzeImage_success_updatesUiStateToSuccess() throws InterruptedException {
        Prediction prediction = new Prediction("Dress", 95.0);
        when(useCase.execute(any(File.class))).thenReturn(new Result.Success<>(prediction));

        viewModel.analyzeImage(new File("fake/path"));
        Thread.sleep(100); // Allow executor to run

        assertEquals(MainUiState.State.SUCCESS, viewModel.getUiState().getValue().getState());
        assertEquals("Dress", viewModel.getUiState().getValue().getPrediction().getPrediction());
    }

    @Test
    public void analyzeImage_error_updatesUiStateToError() throws InterruptedException {
        when(useCase.execute(any(File.class))).thenReturn(new Result.Error<>("Network Failed"));

        viewModel.analyzeImage(new File("fake/path"));
        Thread.sleep(100); // Allow executor to run

        assertEquals(MainUiState.State.ERROR, viewModel.getUiState().getValue().getState());
        assertEquals("Network Failed", viewModel.getUiState().getValue().getErrorMessage());
    }
}
