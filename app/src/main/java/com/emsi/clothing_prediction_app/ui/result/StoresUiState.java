package com.emsi.clothing_prediction_app.ui.result;

import com.emsi.clothing_prediction_app.domain.model.Store;

import java.util.List;

/**
 * Represents the possible UI states for the "nearby stores" section of
 * {@link ResultActivity}.
 *
 * <p>States:
 * <ul>
 *   <li>{@link State#IDLE}    — section hidden, user has not requested a search yet</li>
 *   <li>{@link State#LOADING} — location obtained, Places API call in-flight</li>
 *   <li>{@link State#SUCCESS} — list of stores returned (may be empty)</li>
 *   <li>{@link State#ERROR}   — network error or permission denied</li>
 * </ul>
 */
public final class StoresUiState {

    public enum State { IDLE, LOADING, SUCCESS, ERROR }

    private final State state;
    private final List<Store> stores;
    private final String errorMessage;

    private StoresUiState(State state, List<Store> stores, String errorMessage) {
        this.state = state;
        this.stores = stores;
        this.errorMessage = errorMessage;
    }

    /** Initial state — nearby section is hidden. */
    public static StoresUiState idle() {
        return new StoresUiState(State.IDLE, null, null);
    }

    /** Spinner visible; waiting for location + API response. */
    public static StoresUiState loading() {
        return new StoresUiState(State.LOADING, null, null);
    }

    /**
     * Stores list received.
     *
     * @param stores May be empty if no stores were found nearby.
     */
    public static StoresUiState success(List<Store> stores) {
        return new StoresUiState(State.SUCCESS, stores, null);
    }

    /** An error occurred (network failure, permission denied, API error). */
    public static StoresUiState error(String message) {
        return new StoresUiState(State.ERROR, null, message);
    }

    public State       getState()        { return state; }
    public List<Store> getStores()       { return stores; }
    public String      getErrorMessage() { return errorMessage; }
}
