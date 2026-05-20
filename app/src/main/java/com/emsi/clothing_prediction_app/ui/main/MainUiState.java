package com.emsi.clothing_prediction_app.ui.main;

public class MainUiState {
    public enum State { IDLE, LOADING, SUCCESS, ERROR }

    private final State state;
    private final String errorMessage;
    private final com.emsi.clothing_prediction_app.domain.model.Prediction prediction;

    private MainUiState(State state, String errorMessage, com.emsi.clothing_prediction_app.domain.model.Prediction prediction) {
        this.state = state;
        this.errorMessage = errorMessage;
        this.prediction = prediction;
    }

    public static MainUiState idle() {
        return new MainUiState(State.IDLE, null, null);
    }

    public static MainUiState loading() {
        return new MainUiState(State.LOADING, null, null);
    }

    public static MainUiState success(com.emsi.clothing_prediction_app.domain.model.Prediction prediction) {
        return new MainUiState(State.SUCCESS, null, prediction);
    }

    public static MainUiState error(String errorMessage) {
        return new MainUiState(State.ERROR, errorMessage, null);
    }

    public State getState() { return state; }
    public String getErrorMessage() { return errorMessage; }
    public com.emsi.clothing_prediction_app.domain.model.Prediction getPrediction() { return prediction; }
}
