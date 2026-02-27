# 🚗 Car Details App - Visual Diagrams & Architecture

## 🏗️ Complete Architecture Diagram

```
┌────────────────────────────────────────────────────────────────────────────┐
│                         ANDROID APPLICATION LAYER                          │
│                                                                              │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                        PRESENTATION LAYER                            │  │
│  │                     (Jetpack Compose + Material3)                    │  │
│  │                                                                      │  │
│  │  ┌─────────────────────────────────────────────────────────────┐   │  │
│  │  │ MainActivity                                                 │   │  │
│  │  │ └─ Sets up Compose UI with Scaffold & Theme                │   │  │
│  │  └─────────────────────────────────────────────────────────────┘   │  │
│  │                              ↓                                      │  │
│  │  ┌─────────────────────────────────────────────────────────────┐   │  │
│  │  │ CarListScreen                                               │   │  │
│  │  │ ├─ LazyColumn (efficient list rendering)                   │   │  │
│  │  │ ├─ CarCard composable (individual car item)                │   │  │
│  │  │ ├─ LoadingScreen (shows spinner)                           │   │  │
│  │  │ └─ ErrorScreen (shows error + retry button)                │   │  │
│  │  └─────────────────────────────────────────────────────────────┘   │  │
│  │                              ↓                                      │  │
│  │  ┌─────────────────────────────────────────────────────────────┐   │  │
│  │  │ AsyncImage (Coil)                                           │   │  │
│  │  │ └─ Async image loading with caching                        │   │  │
│  │  └─────────────────────────────────────────────────────────────┘   │  │
│  │                                                                      │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
│                              ↓                                              │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                     BUSINESS LOGIC LAYER                             │  │
│  │                  (ViewModel + Coroutines)                            │  │
│  │                                                                      │  │
│  │  ┌─────────────────────────────────────────────────────────────┐   │  │
│  │  │ CarListViewModel                                            │   │  │
│  │  │ ├─ viewModelScope.launch { }  (Coroutine scope)            │   │  │
│  │  │ ├─ _uiState: MutableStateFlow<CarListUiState>             │   │  │
│  │  │ │  ├─ Loading state (initial)                             │   │  │
│  │  │ │  ├─ Success(cars: List<Car>)                            │   │  │
│  │  │ │  └─ Error(message: String)                              │   │  │
│  │  │ ├─ fetchCars() (suspend function)                         │   │  │
│  │  │ └─ retry() (error handling)                               │   │  │
│  │  └─────────────────────────────────────────────────────────────┘   │  │
│  │                              ↓                                      │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
│                                                                              │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                      DATA ACCESS LAYER                               │  │
│  │                   (Repository Pattern)                               │  │
│  │                                                                      │  │
│  │  ┌─────────────────────────────────────────────────────────────┐   │  │
│  │  │ CarRepository                                               │   │  │
│  │  │ ├─ getAllCars(): Result<CarsResponse>                      │   │  │
│  │  │ │  └─ Wraps API call with error handling                   │   │  │
│  │  │ └─ getCarById(id): Result<Car>                             │   │  │
│  │  │    └─ Wraps API call with error handling                   │   │  │
│  │  └─────────────────────────────────────────────────────────────┘   │  │
│  │                              ↓                                      │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
│                                                                              │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                      NETWORK LAYER                                   │  │
│  │                    (Retrofit + OkHttp)                               │  │
│  │                                                                      │  │
│  │  ┌─────────────────────────────────────────────────────────────┐   │  │
│  │  │ CarApiService (Retrofit Interface)                          │   │  │
│  │  │ ├─ @GET("/api/cars")                                        │   │  │
│  │  │ │  └─ suspend fun getAllCars(): CarsResponse               │   │  │
│  │  │ └─ @GET("/api/cars/{id}")                                  │   │  │
│  │  │    └─ suspend fun getCarById(@Path("id") id: Int): Car    │   │  │
│  │  └─────────────────────────────────────────────────────────────┘   │  │
│  │                              ↓                                      │  │
│  │  ┌─────────────────────────────────────────────────────────────┐   │  │
│  │  │ RetrofitInstance (Configuration)                            │   │  │
│  │  │ ├─ BASE_URL: String = "https://your-api.com/"              │   │  │
│  │  │ ├─ OkHttpClient (with logging interceptor)                 │   │  │
│  │  │ ├─ GsonConverterFactory (JSON parsing)                     │   │  │
│  │  │ └─ Retrofit builder (timeout: 30 seconds)                  │   │  │
│  │  └─────────────────────────────────────────────────────────────┘   │  │
│  │                              ↓                                      │  │
│  │  ┌─────────────────────────────────────────────────────────────┐   │  │
│  │  │ OkHttp                                                       │   │  │
│  │  │ ├─ HTTP Client Library                                      │   │  │
│  │  │ ├─ Logging Interceptor (request/response logging)          │   │  │
│  │  │ ├─ Connection Timeout (30 seconds)                         │   │  │
│  │  │ └─ Read/Write Timeout (30 seconds)                         │   │  │
│  │  └─────────────────────────────────────────────────────────────┘   │  │
│  │                              ↓                                      │  │
│  │  ┌─────────────────────────────────────────────────────────────┐   │  │
│  │  │ Gson                                                        │   │  │
│  │  │ └─ JSON Serialization/Deserialization                      │   │  │
│  │  │    ├─ Converts JSON → Kotlin objects                       │   │  │
│  │  │    └─ Uses @SerializedName for field mapping              │   │  │
│  │  └─────────────────────────────────────────────────────────────┘   │  │
│  │                                                                      │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
│                                                                              │
└────────────────────────────────────────────────────────────────────────────┘
                                    ↓↓↓
                        INTERNET (HTTP/HTTPS)
                                    ↓↓↓
┌────────────────────────────────────────────────────────────────────────────┐
│                    YOUR REMOTE API SERVER                                  │
│                   https://your-api.com/api/cars                            │
│                                                                              │
│  Endpoints:                                                                 │
│  - GET /api/cars        → Returns all cars (CarsResponse)                  │
│  - GET /api/cars/{id}   → Returns single car (Car)                         │
│                                                                              │
└────────────────────────────────────────────────────────────────────────────┘
```

---

## 🔄 Data Flow Sequence Diagram

```
User                  ViewModel              Repository           API Service      Network      Your API
  │                      │                        │                    │              │            │
  │  Open App            │                        │                    │              │            │
  ├─────────────────────→│                        │                    │              │            │
  │                      │                        │                    │              │            │
  │                      │ init { fetchCars() }   │                    │              │            │
  │                      ├──────────────────────→ │                    │              │            │
  │                      │                        │                    │              │            │
  │                      │  setState(LOADING)     │                    │              │            │
  │←─────────────────────┤                        │                    │              │            │
  │                      │                        │ getAllCars()       │              │            │
  │                      │                        ├──────────────────→ │              │            │
  │                      │                        │                    │              │            │
  │  Show Spinner        │                        │                    │ HTTP GET     │            │
  │◄─ Loading ──────────│                        │                    ├────────────→ │            │
  │                      │                        │                    │              │            │
  │                      │                        │                    │         Parse & Process  │
  │                      │                        │                    │◄────────────┤            │
  │                      │                        │                    │              │ 200 OK    │
  │                      │                        │              JSON Response◄──────┤            │
  │                      │                        │◄──────────────────┤              │            │
  │                      │                        │                    │              │            │
  │                      │ CarsResponse           │                    │              │            │
  │                      │◄────────────────────────                    │              │            │
  │                      │                        │                    │              │            │
  │                      │ Gson Parsing           │                    │              │            │
  │                      │ JSON → Kotlin Objects  │                    │              │            │
  │                      │                        │                    │              │            │
  │                      │ setState(SUCCESS(cars))│                    │              │            │
  │◄─────────────────────┤                        │                    │              │            │
  │                      │                        │                    │              │            │
  │ StateFlow Update     │                        │                    │              │            │
  │ Recompose Compose    │                        │                    │              │            │
  │                      │                        │                    │              │            │
  │ Render CarList       │                        │                    │              │            │
  │ Show Cars            │                        │                    │              │            │
  ├──────────────────────────────────────────────────────────────────────────────────────────────→│
  │                      │                        │                    │              │            │
  │ Load Images (Coil)   │                        │                    │              │            │
  ├──────────────────────────────────────────────────────────────────→ Load Image URLs
  │                      │                        │                    │              │            │
  │ Async Loading...     │                        │                    │              │            │
  │ With Caching         │                        │                    │              │            │
  │                      │                        │                    │              │            │
  │ Complete!            │                        │                    │              │            │
  ├──────────────────────────────────────────────────────────────────────────────────────────────→│
  │                      │                        │                    │              │            │
  │ [If Error]           │                        │                    │              │            │
  │ setState(ERROR)      │                        │                    │              │            │
  │◄──────────────────────                        │                    │              │            │
  │                      │                        │                    │              │            │
  │ Show Error Message   │                        │                    │              │            │
  │ + Retry Button       │                        │                    │              │            │
  ├──────────────────────────────────────────────────────────────────────────────────────────────→│
  │                      │                        │                    │              │            │
  │ Tap Retry            │                        │                    │              │            │
  ├─────────────────────→│ retry() → fetchCars()  │                    │              │            │
  │                      │ (Repeat from step 2)   │                    │              │            │
  │                      │                        │                    │              │            │
```

---

## 📊 State Machine Diagram

```
┌────────────────────────────────────────────────────────────────┐
│                 CarListUiState State Machine                    │
└────────────────────────────────────────────────────────────────┘

     START
       │
       ↓
   ┌─────────┐
   │ LOADING │  ← Init state, fetching cars from API
   │ ░░░░░░░ │
   └────┬────┘
        │
        ├──────────────────────────┬──────────────────────────┐
        │                          │                          │
        ↓ (Success)                ↓ (Error)                  ↓ (Timeout)
   ┌──────────┐               ┌────────────┐               ┌─────────┐
   │ SUCCESS  │               │   ERROR    │───retry──────→│ LOADING │
   │ (cars)   │               │ (message)  │               │         │
   │ ████████ │               │ ✗ ✗ ✗     │               └─────────┘
   └──────────┘               └────────────┘
        │                          │
        │                          │
        ↓ (Display)                ↓ (Show)
   [Show CarList]           [Show Error Screen]
        │                          │
        └──────────────┬───────────┘
                       │
                       ↓
                    [Update]

Transitions:
  - LOADING → SUCCESS: Data fetched successfully
  - LOADING → ERROR: Network/parsing error
  - ERROR → LOADING: User taps "Retry"
  - SUCCESS → SUCCESS: UI updates (no change in state)
```

---

## 📁 File Dependency Diagram

```
MainActivity.kt
    │
    └─→ GlaAppTheme
    └─→ CarListScreen.kt
            │
            ├─→ CarListViewModel
            │     │
            │     └─→ CarRepository
            │           │
            │           └─→ RetrofitInstance
            │                 │
            │                 ├─→ CarApiService
            │                 ├─→ OkHttpClient
            │                 └─→ GsonConverterFactory
            │
            ├─→ LazyColumn
            │     │
            │     └─→ CarCard
            │           │
            │           └─→ AsyncImage (Coil)
            │
            ├─→ LoadingScreen
            └─→ ErrorScreen

CarDetailScreen.kt
    │
    └─→ Car model
    └─→ Material3 Components
```

---

## 🔐 Security Architecture

```
┌─────────────────────────────────────────────────────────┐
│          SECURITY LAYERS                                 │
├─────────────────────────────────────────────────────────┤
│                                                          │
│ Application Layer                                        │
│ ├─ Input validation                                     │
│ ├─ Error isolation                                      │
│ └─ Permission management                                │
│                                                          │
│ Network Layer                                            │
│ ├─ HTTPS enforcement                                    │
│ ├─ Certificate validation                               │
│ ├─ 30-second timeout (prevents hanging)                 │
│ └─ Request/response logging (disabled in production)    │
│                                                          │
│ API Security (Your responsibility)                       │
│ ├─ Authentication tokens                                │
│ ├─ Rate limiting                                        │
│ ├─ Request validation                                   │
│ └─ Response validation                                  │
│                                                          │
│ Device Level                                             │
│ ├─ Android manifest permissions                         │
│ ├─ Runtime permissions                                  │
│ └─ Network security configuration                       │
│                                                          │
└─────────────────────────────────────────────────────────┘
```

---

## 🎯 Component Interaction Diagram

```
┌─────────────────────────────────────────────────────────────┐
│ Android Framework (Lifecycle)                               │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│ Activity / Fragment                                         │
│ ├─ onCreate()                                               │
│ ├─ onStart()                                                │
│ ├─ onResume()                                               │
│ ├─ onPause()                                                │
│ ├─ onStop()                                                 │
│ └─ onDestroy() ──→ ViewModel cleared ──→ Coroutines cancel  │
│                                                              │
└─────────────────────────────────────────────────────────────┘
                           ↑
                           │
                    [Communicates via]
                           │
                           ↓
┌─────────────────────────────────────────────────────────────┐
│ ViewModel (Lifecycle-aware)                                 │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│ ┌─ viewModelScope (Coroutine scope)                         │
│ │  └─ Tied to ViewModel lifecycle                          │
│ │     └─ Automatically cancels on onCleared()              │
│ │                                                            │
│ └─ StateFlow (_uiState)                                    │
│    └─ Emits UI state changes                               │
│       └─ Compose collects and recomposes                   │
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

---

## 🎨 UI Component Tree

```
Scaffold
├─ TopAppBar (implicit from Material3)
└─ Content
    └─ CarListScreen
        ├─ When (uiState)
        │
        ├─ LoadingScreen
        │ └─ Box
        │    └─ CircularProgressIndicator
        │
        ├─ CarListContent
        │ └─ LazyColumn
        │    └─ items(cars)
        │       └─ CarCard
        │           ├─ Card
        │           │ ├─ AsyncImage
        │           │ └─ Column
        │           │    ├─ Text (brand)
        │           │    ├─ Text (name)
        │           │    ├─ Text (description)
        │           │    └─ DetailRow (year, color, price, mileage)
        │           │
        │           └─ DetailRow
        │               ├─ Text (label)
        │               └─ Text (value)
        │
        └─ ErrorScreen
            └─ Box
                └─ Column
                    ├─ Text (title)
                    ├─ Text (message)
                    └─ Button (retry)
```

---

## 📈 Performance Metrics

```
┌─────────────────────────────────────────────────────────┐
│ App Performance Targets                                  │
├─────────────────────────────────────────────────────────┤
│                                                          │
│ Startup Time:        < 1 second                          │
│ API Call Time:       < 3 seconds (with good network)     │
│ UI Render Time:      < 16ms (60 FPS)                     │
│ Image Load Time:     2-5 seconds (async, cached)         │
│ Memory Usage:        < 100MB                             │
│ Network Timeout:     30 seconds (configurable)           │
│ List Scroll FPS:     60 FPS (LazyColumn optimization)   │
│ Image Cache Size:    Automatic (Coil manages)            │
│                                                          │
└─────────────────────────────────────────────────────────┘
```

---

## 🧪 Testing Architecture

```
┌──────────────────────────────────────────────────────┐
│ Unit Tests (ViewModel & Repository)                  │
├──────────────────────────────────────────────────────┤
│ ├─ CarRepositoryTest                                │
│ │  ├─ testFetchCarsSuccess()                        │
│ │  └─ testFetchCarsError()                          │
│ │                                                    │
│ └─ CarListViewModelTest                             │
│    ├─ testInitialState()                            │
│    ├─ testFetchCarsSuccess()                        │
│    └─ testRetryAfterError()                         │
│                                                      │
└──────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────┐
│ Integration Tests (API + Repository)                 │
├──────────────────────────────────────────────────────┤
│ ├─ Mock API responses                               │
│ ├─ Test JSON parsing                                │
│ └─ Test error handling                              │
│                                                      │
└──────────────────────────────────────────────────────┘

┌──────────────────────────────────────────────────────┐
│ UI Tests (Compose Components)                        │
├──────────────────────────────────────────────────────┤
│ ├─ CarListScreenTest                                │
│ │  ├─ testLoadingScreen()                           │
│ │  ├─ testCarListDisplay()                          │
│ │  └─ testErrorScreen()                             │
│ │                                                    │
│ └─ CarCardTest                                      │
│    ├─ testCarCardRendering()                        │
│    └─ testImageLoading()                            │
│                                                      │
└──────────────────────────────────────────────────────┘
```

---

This comprehensive visual guide shows the complete structure, flow, and interaction of your Car Details Android application!

