# AI Clothing Finder App

A professional Android application demonstrating Clean Architecture principles, automated unit testing, and custom Material UI without relying on heavy frontend frameworks like Compose. The application lets users select images (either from the gallery or the camera) and posts to a prediction endpoint.

## Setup Instructions

1. **Prerequisites**: Android Studio Jellyfish or any IDE supporting API 24+ and Java 8.
2. **Open Project**: Import the repository via Android Studio.
3. **Build & Run**: Run the `app` configuration on an emulator (API 24+) or real device.

## Testing

This project incorporates local unit tests for its main use cases and ViewModel.

To run tests:
```bash
./gradlew test
```

## Architecture Diagram (Data Flow)

```mermaid
graph TD
    UI[MainActivity/ResultActivity] -->|Input Image File| VM[MainViewModel]
    VM -->|execute| UC[PredictImageUseCase]
    UC -->|predictImage| Rep[PredictionRepository]
    Rep -->|multipart POST| API[Retrofit ApiClient/ApiService]
    API -->|"Response (JSON)"| Rep
    Rep -->|"Result.Success(Prediction)"| UC
    UC -->|"Result.Success"| VM
    VM -->|"LiveData UI Update"| UI
```
