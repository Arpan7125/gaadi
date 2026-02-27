# Android Car Details App - Setup Guide

## 🎯 Overview

This is a complete Android application that fetches and displays car details from a remote API. It's built with modern Android technologies and best practices.

## ✅ What's Implemented

### 1. **Network Layer**
- ✅ Retrofit for HTTP requests
- ✅ OkHttp with logging interceptor for debugging
- ✅ Gson for JSON serialization/deserialization
- ✅ Timeout configuration (30 seconds)
- ✅ Error handling and retry logic

### 2. **Async Operations**
- ✅ Kotlin Coroutines for asynchronous tasks
- ✅ ViewModel with viewModelScope
- ✅ StateFlow for reactive UI updates
- ✅ Suspend functions for API calls

### 3. **UI Components**
- ✅ Jetpack Compose for modern UI
- ✅ Material Design 3 components
- ✅ Car list screen with LazyColumn
- ✅ Individual car card components
- ✅ Image loading with Coil
- ✅ Loading and error states
- ✅ Car detail screen (bonus)

### 4. **Architecture**
- ✅ MVVM pattern with ViewModel
- ✅ Repository pattern for data access
- ✅ Separation of concerns
- ✅ Dependency injection ready

## 📦 Dependencies Added

```toml
# Retrofit & Networking
retrofit = "2.11.0"
okhttp = "4.12.0"

# JSON Processing
gson = "2.10.1"

# Image Loading
coil = "2.5.0"

# Async Programming
coroutines = "1.7.3"
```

## 🚀 Quick Start

### Step 1: Update API Endpoint

Edit `app/src/main/java/com/example/glaapp/data/api/RetrofitInstance.kt`:

```kotlin
private const val BASE_URL = "https://your-actual-api-endpoint.com/"
```

### Step 2: Build the Project

```bash
# In terminal/command prompt
cd F:\glaApp
./gradlew build
```

Or use Android Studio:
- File → Sync Now
- Build → Make Project

### Step 3: Run the App

```bash
./gradlew installDebug
```

Or click "Run" in Android Studio.

## 📁 Project Structure

```
app/src/main/
├── java/com/example/glaapp/
│   ├── data/
│   │   ├── api/
│   │   │   ├── CarApiService.kt      # Retrofit API interface
│   │   │   └── RetrofitInstance.kt   # Retrofit setup
│   │   ├── model/
│   │   │   └── Car.kt                # Data models
│   │   └── repository/
│   │       └── CarRepository.kt      # Data repository
│   ├── di/
│   │   └── AppDependencies.kt        # Dependency injection
│   ├── ui/
│   │   ├── screens/
│   │   │   ├── CarListScreen.kt      # Main list screen
│   │   │   └── CarDetailScreen.kt    # Detail screen
│   │   ├── theme/                    # UI theme
│   │   └── viewmodel/
│   │       └── CarListViewModel.kt   # ViewModel
│   └── MainActivity.kt               # Entry point
└── AndroidManifest.xml               # App permissions
```

## 🔌 API Contract

### Endpoint 1: Get All Cars
```
GET https://your-api.com/api/cars
```

**Expected Response:**
```json
{
  "success": true,
  "cars": [
    {
      "id": 1,
      "name": "Model S Plaid",
      "brand": "Tesla",
      "price": 94990.00,
      "year": 2024,
      "color": "Pearl White Multi-Coat",
      "image": "https://example.com/image.jpg",
      "description": "Electric sedan with autopilot",
      "mileage": "0 miles"
    }
  ]
}
```

### Endpoint 2: Get Single Car (Optional)
```
GET https://your-api.com/api/cars/{id}
```

**Expected Response:**
```json
{
  "id": 1,
  "name": "Model S Plaid",
  "brand": "Tesla",
  "price": 94990.00,
  "year": 2024,
  "color": "Pearl White Multi-Coat",
  "image": "https://example.com/image.jpg",
  "description": "Electric sedan with autopilot",
  "mileage": "0 miles"
}
```

## 🛠️ Key Components Explained

### CarListViewModel
Manages data fetching and UI state:
```kotlin
// Usage in Compose
val viewModel: CarListViewModel = viewModel()
val uiState = viewModel.uiState.collectAsState().value
```

States:
- `Loading`: Shows loading spinner
- `Success`: Displays car list
- `Error`: Shows error message with retry button

### RetrofitInstance
Configures HTTP client:
- Base URL: Your API endpoint
- Logging: All HTTP requests/responses logged
- Timeouts: 30 seconds for connections
- Interceptors: Logs all network activity

### CarRepository
Wraps API calls with error handling:
```kotlin
suspend fun getAllCars(): Result<CarsResponse>
suspend fun getCarById(id: Int): Result<Car>
```

## 🌐 Testing with Mock Data

For testing without a real API, use the mock data in `API_CONFIGURATION.md`:

1. Copy sample JSON from the file
2. Use a local mock server (json-server, MockServer)
3. Or modify RetrofitInstance for local testing

## 📋 Permissions

The app requires these permissions (already added):

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

These are in `app/src/main/AndroidManifest.xml`.

## 🐛 Debugging

### View Network Logs
Enable detailed logging in `RetrofitInstance.kt`:

```kotlin
loggingInterceptor.level = HttpLoggingInterceptor.Level.BODY
```

View logs:
```bash
adb logcat | grep okhttp
```

### Logcat Filtering
In Android Studio:
1. Open Logcat tab
2. Filter: `RetrofitInstance` or `CarRepository`
3. Watch real-time logs

## ⚠️ Common Issues

### App Crashes on Start
- **Issue**: API endpoint not accessible
- **Solution**: 
  1. Check `BASE_URL` in RetrofitInstance
  2. Verify internet connectivity
  3. Check API is running

### Images Not Loading
- **Issue**: Image URLs invalid or Coil not working
- **Solution**:
  1. Verify image URLs in API response
  2. Check internet permission
  3. Use valid HTTPS URLs

### No Data Showing
- **Issue**: API response format doesn't match model
- **Solution**:
  1. Check JSON response matches Car.kt model
  2. Verify field names match @SerializedName
  3. Check API endpoint URL

### Build Errors
- **Issue**: Gradle sync fails
- **Solution**:
  1. File → Sync Now
  2. Build → Clean Project
  3. Build → Rebuild Project

## 🎨 UI Customization

### Change Theme
Edit `app/src/main/java/com/example/glaapp/ui/theme/Theme.kt`

### Modify Car Card Layout
Edit `ui/screens/CarListScreen.kt` - `CarCard()` composable

### Add Navigation
For multi-screen app, implement navigation:
```kotlin
// Add androidx.navigation:navigation-compose dependency
// Use NavController in MainActivity
```

## 📊 Data Flow

```
API Endpoint
    ↓
RetrofitInstance (HTTP Request)
    ↓
CarApiService (Retrofit Interface)
    ↓
CarRepository (Wraps calls, handles errors)
    ↓
CarListViewModel (Coroutines, StateFlow)
    ↓
CarListScreen (Observes UI State)
    ↓
Compose UI (Displays cars)
```

## 🔐 Security Notes

- ✅ API calls are encrypted (HTTPS)
- ✅ Timeouts prevent hanging connections
- ✅ OkHttp logging can be disabled in production
- ✅ Sensitive data should be stored securely

For production:
1. Use BuildConfig for base URL
2. Implement certificate pinning
3. Remove detailed logging
4. Add authentication headers

## 📱 Testing Checklist

- [ ] API endpoint configured correctly
- [ ] Internet permission enabled
- [ ] App builds without errors
- [ ] Loading screen appears initially
- [ ] Cars load and display
- [ ] Images load from URLs
- [ ] Error handling works (disconnect network)
- [ ] Retry button works

## 🚀 Next Steps

1. **Configure API**: Update BASE_URL
2. **Test**: Build and run
3. **Monitor**: Watch logcat for issues
4. **Enhance**: Add features as needed

Optional enhancements:
- Add search/filter
- Implement favorites
- Add pagination
- Local database caching (Room)
- Dependency injection (Hilt)
- Unit/UI tests

## 📚 Documentation Files

- `README.md` - Main documentation
- `API_CONFIGURATION.md` - API details and mock data
- `SETUP_GUIDE.md` - This file

## 🆘 Support

Check these resources if you encounter issues:
1. Review logcat output
2. Check `API_CONFIGURATION.md` for API format
3. Verify network connectivity
4. Ensure API endpoint is accessible
5. Check JSON response format

## ✨ Features Implemented

- [x] Retrofit HTTP client setup
- [x] Gson JSON parsing
- [x] Coil image loading
- [x] Coroutines for async operations
- [x] ViewModel with StateFlow
- [x] Repository pattern
- [x] MVVM architecture
- [x] Error handling & retry
- [x] Loading states
- [x] Material Design 3 UI
- [x] List and detail screens
- [x] API permission handling

---

**Happy coding! 🎉**

