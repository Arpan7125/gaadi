# Car Details Application

A comprehensive Android application built with Jetpack Compose that fetches and displays car details from a remote API. The app uses modern Android development technologies including Coroutines, Retrofit, GSon, and Coil.

## Features

- ✅ **Fetch Car Data from API**: Uses Retrofit to fetch car details from a remote endpoint
- ✅ **Coroutines Support**: Asynchronous data fetching using Kotlin Coroutines
- ✅ **Image Loading**: Lazy loading of car images using Coil
- ✅ **Error Handling**: Graceful error handling with retry functionality
- ✅ **Loading States**: Visual feedback during data fetching
- ✅ **MVVM Architecture**: Clean separation of concerns using ViewModel
- ✅ **Jetpack Compose UI**: Modern, declarative UI framework
- ✅ **Fully Type-Safe**: Built entirely with Kotlin

## Architecture

The application follows the MVVM (Model-View-ViewModel) architecture pattern:

```
UI Layer (Compose)
    ↓
ViewModel (CarListViewModel)
    ↓
Repository (CarRepository)
    ↓
Network Layer (Retrofit + OkHttp)
    ↓
API Service (CarApiService)
```

## Project Structure

```
app/src/main/java/com/example/glaapp/
├── data/
│   ├── api/
│   │   ├── CarApiService.kt          # Retrofit API interface
│   │   └── RetrofitInstance.kt       # Retrofit configuration
│   ├── model/
│   │   └── Car.kt                    # Data models (Car, CarsResponse)
│   └── repository/
│       └── CarRepository.kt          # Repository for data operations
├── di/
│   └── AppDependencies.kt            # Dependency injection
├── ui/
│   ├── screens/
│   │   └── CarListScreen.kt          # Main UI composables
│   ├── theme/
│   │   ├── Color.kt
│   │   ├── Theme.kt
│   │   └── Type.kt
│   └── viewmodel/
│       └── CarListViewModel.kt       # ViewModel with coroutines
└── MainActivity.kt                   # Main activity
```

## Dependencies

### Core Android
- `androidx.core:core-ktx` - Android core extensions
- `androidx.activity:activity-compose` - Activity integration with Compose
- `androidx.lifecycle:lifecycle-runtime-ktx` - Lifecycle management
- `androidx.compose:material3` - Material Design 3 components

### Networking
- `com.squareup.retrofit2:retrofit` - HTTP client library
- `com.squareup.retrofit2:converter-gson` - JSON converter for Retrofit
- `com.squareup.okhttp3:okhttp` - HTTP client
- `com.squareup.okhttp3:logging-interceptor` - HTTP logging

### JSON Processing
- `com.google.code.gson:gson` - JSON serialization/deserialization

### Image Loading
- `io.coil-kt:coil-compose` - Image loading library for Compose

### Async Programming
- `org.jetbrains.kotlinx:kotlinx-coroutines-core` - Coroutines core
- `org.jetbrains.kotlinx:kotlinx-coroutines-android` - Android Coroutines

## Setup Instructions

### 1. Update API Endpoint

Open `app/src/main/java/com/example/glaapp/data/api/RetrofitInstance.kt` and update the `BASE_URL`:

```kotlin
private const val BASE_URL = "https://your-api-endpoint.com/"
```

### 2. Expected API Response Format

Your API should return data in the following format:

```json
{
  "success": true,
  "cars": [
    {
      "id": 1,
      "name": "Model S",
      "brand": "Tesla",
      "price": 79990.00,
      "year": 2024,
      "color": "Pearl White",
      "image": "https://example.com/image1.jpg",
      "description": "Premium electric sedan with autopilot",
      "mileage": "0 miles"
    }
  ]
}
```

### 3. API Endpoints Required

The application expects the following endpoints:

#### Get All Cars
```
GET /api/cars
Response: CarsResponse object
```

#### Get Car by ID
```
GET /api/cars/{id}
Response: Car object
```

### 4. Build and Run

```bash
# Build the project
./gradlew build

# Run the application
./gradlew installDebug
```

Or use Android Studio to build and run the project.

## Key Components

### CarListViewModel
Manages the UI state using coroutines:
- `uiState`: StateFlow that emits Loading, Success, and Error states
- `fetchCars()`: Fetches all cars from the repository
- `retry()`: Retries the fetch operation

### CarRepository
Handles data operations:
- `getAllCars()`: Fetches all cars
- `getCarById()`: Fetches a specific car by ID

### RetrofitInstance
Configures Retrofit with:
- Base URL configuration
- GSon converter for JSON serialization
- OkHttp logging interceptor for debugging
- Connection and read timeouts

### UI Components
- `CarListScreen()`: Main screen displaying the car list
- `CarCard()`: Individual car card with image, details
- `LoadingScreen()`: Shows loading indicator
- `ErrorScreen()`: Shows error message with retry button

## Handling Network Requests

The app uses Kotlin Coroutines for handling network requests:

```kotlin
viewModelScope.launch {
    try {
        _uiState.value = CarListUiState.Loading
        val result = repository.getAllCars()
        result.onSuccess { response ->
            _uiState.value = CarListUiState.Success(response.cars)
        }
        result.onFailure { exception ->
            _uiState.value = CarListUiState.Error(exception.message ?: "Unknown error")
        }
    } catch (e: Exception) {
        _uiState.value = CarListUiState.Error(e.message ?: "Unknown error")
    }
}
```

## Debugging

### Enable HTTP Logging
HTTP requests and responses are logged at the BODY level by default. You can change the logging level in `RetrofitInstance.kt`:

```kotlin
loggingInterceptor.level = HttpLoggingInterceptor.Level.HEADERS  // or BASIC, NONE
```

### Logcat Filtering
Filter Retrofit logs:
```
adb logcat | grep -E "okhttp|Retrofit"
```

## Error Handling

The app handles errors gracefully:
1. **Network Errors**: Shows error message with retry button
2. **Parsing Errors**: Caught and displayed to user
3. **Timeout Errors**: Connection timeout is set to 30 seconds
4. **JSON Parsing**: GSon handles lenient parsing for flexible API responses

## Permissions Required

The app requires the following permissions in `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

## Future Enhancements

- Add Hilt for dependency injection
- Implement local database caching with Room
- Add search and filter functionality
- Implement pagination for large datasets
- Add car details screen
- Add favorites/bookmarks feature
- Implement offline mode

## Testing

### Unit Tests
Create tests for the repository and ViewModel:

```kotlin
@Test
fun testFetchCarsSuccess() {
    // Test successful API call
}

@Test
fun testFetchCarsError() {
    // Test error handling
}
```

### UI Tests
Test Compose components:

```kotlin
@Test
fun testCarListScreen() {
    // Test UI rendering
}
```

## Troubleshooting

### App Crashes on Startup
- Check that the API endpoint is correct and accessible
- Ensure internet permission is added to AndroidManifest.xml
- Check logcat for detailed error messages

### Images Not Loading
- Verify image URLs in API response are valid
- Check that Coil dependencies are properly added
- Ensure internet connectivity

### API Calls Not Working
- Check BASE_URL in RetrofitInstance.kt
- Verify API endpoint structure matches expected format
- Check API response JSON format matches Car model

## License

This project is open source and available under the MIT License.

## Support

For issues, questions, or suggestions, please create an issue in the repository.

