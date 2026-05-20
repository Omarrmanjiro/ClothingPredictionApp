# Design Decisions & Architecture

## Clean Architecture in Java

The project follows the standard **Clean Architecture** combined with MVVM principles natively supported by `androidx.lifecycle`.

1. **Domain Layer (`domain/`)**: Pure Java logic. Contains models (`Prediction`) and UseCases (`PredictImageUseCase`). Agnostic to Android specifics.
2. **Data Layer (`data/`)**: Uses Retrofit to satisfy data requirements. Contains the repository which translates network results/errors into domains's `Result` wrapper.
3. **UI Layer (`ui/`)**: Contains `ViewModel` and `Activity` observing updates. State is modeled via `MainUiState` mapping to standard UI configurations (Idle, Loading, Success, Error).

## Error Handling

Errors are safely propagated using a generic class `Result<T>`. This allows the repository to catch specific exceptions (like IO / timeouts) and represent them cleanly as strings rather than throwing runtime exceptions that could crash the application. The UseCase forwards this safely.

## Manual Dependency Injection

Instead of drawing on libraries like Hilt or Dagger which introduce complex build dependencies, this repository showcases pure object-oriented Dependency Injection via the App class singleton and factory instantiation at the entry points (`ViewModelProvider.Factory`).

## Exclusions & Pure Java

This app restricts itself to core Java features. Without Kotlin Flow or Coroutines, asynchronous operations are cleanly modeled via `ExecutorService` communicating back to the main thread via Android's `LiveData.postValue()`.
