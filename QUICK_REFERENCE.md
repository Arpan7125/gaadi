# 🚗 Car Details App - Quick Reference Card

## ⚡ Quick Commands

### Build & Run
```bash
cd F:\glaApp
./gradlew build          # Build project
./gradlew installDebug   # Install on device
./gradlew clean build    # Clean build
```

### View Logs
```bash
adb logcat | grep okhttp              # Network logs
adb logcat | grep CarListViewModel    # ViewModel logs
adb logcat | grep Retrofit            # Retrofit logs
```

### API Testing
```bash
# Test GET endpoint
curl -X GET "https://your-api.com/api/cars"

# Test GET by ID
curl -X GET "https://your-api.com/api/cars/1"
```

---

## 📝 Configuration Checklist

- [ ] Update BASE_URL in `RetrofitInstance.kt`
- [ ] Verify API returns correct JSON format
- [ ] Check internet permission in `AndroidManifest.xml`
- [ ] Build project: `./gradlew build`
- [ ] Run: `./gradlew installDebug`
- [ ] Monitor logcat for errors

---

## 🔑 Key Files & Locations

| File | Purpose | Path |
|------|---------|------|
| API Endpoint | Network config | `data/api/RetrofitInstance.kt` |
| API Interface | Retrofit endpoints | `data/api/CarApiService.kt` |
| Data Model | Car data structure | `data/model/Car.kt` |
| Repository | Data access layer | `data/repository/CarRepository.kt` |
| ViewModel | State management | `ui/viewmodel/CarListViewModel.kt` |
| List Screen | Main UI | `ui/screens/CarListScreen.kt` |
| Detail Screen | Car details | `ui/screens/CarDetailScreen.kt` |
| Permissions | App permissions | `AndroidManifest.xml` |
| Dependencies | Library versions | `gradle/libs.versions.toml` |
| App Config | Build settings | `app/build.gradle.kts` |

---

## 🎯 Update API Endpoint (Required)

File: `app/src/main/java/com/example/glaapp/data/api/RetrofitInstance.kt`

**Change this:**
```kotlin
private const val BASE_URL = "https://api.example.com/"
```

**To your API:**
```kotlin
private const val BASE_URL = "https://your-actual-api.com/"
```

---

## 📋 Expected API Response Format

### GET /api/cars
```json
{
  "success": true,
  "cars": [
    {
      "id": 1,
      "name": "Model Name",
      "brand": "Brand",
      "price": 50000.00,
      "year": 2024,
      "color": "Color",
      "image": "https://...",
      "description": "...",
      "mileage": "..."
    }
  ]
}
```

### GET /api/cars/{id}
```json
{
  "id": 1,
  "name": "Model Name",
  "brand": "Brand",
  "price": 50000.00,
  "year": 2024,
  "color": "Color",
  "image": "https://...",
  "description": "...",
  "mileage": "..."
}
```

---

## 🔧 Logging Levels

### In RetrofitInstance.kt:

```kotlin
// Verbose - All details
loggingInterceptor.level = HttpLoggingInterceptor.Level.BODY

// Headers only
loggingInterceptor.level = HttpLoggingInterceptor.Level.HEADERS

// Request/Response lines only
loggingInterceptor.level = HttpLoggingInterceptor.Level.BASIC

// No logs (Production)
loggingInterceptor.level = HttpLoggingInterceptor.Level.NONE
```

---

## 🧪 Testing Options

### Option 1: Real API
- Update BASE_URL to your API
- Build and run

### Option 2: json-server (Recommended)
```bash
npm install -g json-server
json-server --watch db.json --port 3000
```

### Option 3: MockServer
```bash
npm install -g @mockserver/mockserver
mockserver -p 8080
```

### Option 4: Postman Mock Server
- Create collection in Postman
- Enable mock server
- Use provided URL

---

## 🐛 Common Issues & Solutions

| Issue | Solution |
|-------|----------|
| **App crashes** | Check BASE_URL, verify internet connection |
| **No data shows** | Verify API response format matches model |
| **Images not loading** | Check image URLs, verify internet permission |
| **Build fails** | Run `./gradlew clean build` |
| **Timeout error** | Check API is running, increase timeout if needed |
| **JSON parse error** | Verify JSON format, check field names |
| **Network refused** | Verify BASE_URL, check firewall |

---

## 📱 Permissions

Already added to `AndroidManifest.xml`:
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

---

## 🚀 Architecture Overview

```
UI (CarListScreen)
    ↓
ViewModel (StateFlow)
    ↓
Repository (Coroutines)
    ↓
Retrofit (Suspend Functions)
    ↓
Your API
```

---

## 💾 Dependencies Summary

```toml
Retrofit:  2.11.0  (HTTP client)
OkHttp:    4.12.0  (HTTP layer)
Gson:      2.10.1  (JSON parsing)
Coil:      2.5.0   (Image loading)
Coroutines: 1.7.3  (Async)
Compose:   2024.09 (UI)
Material3: Latest  (Design)
```

---

## 🔗 Documentation Quick Links

1. **[INDEX.md](INDEX.md)** - Start here for navigation
2. **[README.md](README.md)** - Complete documentation
3. **[SETUP_GUIDE.md](SETUP_GUIDE.md)** - Setup instructions
4. **[API_CONFIGURATION.md](API_CONFIGURATION.md)** - API details
5. **[TESTING_GUIDE.md](TESTING_GUIDE.md)** - Testing approaches
6. **[IMPLEMENTATION_SUMMARY.md](IMPLEMENTATION_SUMMARY.md)** - Implementation details

---

## ✅ Pre-Flight Checklist

```
□ BASE_URL updated
□ API endpoint verified
□ Internet permission enabled
□ Project builds successfully
□ App runs without crashes
□ Data loads from API
□ Images display correctly
□ Error handling works
□ Retry functionality works
```

---

## 🎯 Development Tips

### Debug Network Calls
```kotlin
// In RetrofitInstance.kt, set to BODY
loggingInterceptor.level = HttpLoggingInterceptor.Level.BODY

// View in logcat
adb logcat | grep okhttp
```

### Test Error Handling
1. Disconnect WiFi
2. Tap Retry button
3. Reconnect WiFi
4. Should load successfully

### Monitor Performance
```bash
adb shell dumpsys meminfo | grep glaapp
```

### Test Slow Network
1. Android Emulator → Settings
2. Network throttling
3. Select slow speed
4. Test app behavior

---

## 📊 File Structure at a Glance

```
app/src/main/java/com/example/glaapp/
├── data/                    ← Data layer
├── di/                      ← Dependency injection
├── ui/                      ← UI layer
│   ├── screens/
│   ├── theme/
│   └── viewmodel/
├── util/                    ← Utilities
└── MainActivity.kt
```

---

## 🎓 Learning Path

1. Read [INDEX.md](INDEX.md) - Understand structure
2. Read [README.md](README.md) - Learn about project
3. Update BASE_URL
4. Build & run app
5. Review [TESTING_GUIDE.md](TESTING_GUIDE.md)
6. Customize as needed

---

## 🚀 Ready to Launch?

1. ✅ Update API endpoint
2. ✅ Build project
3. ✅ Test thoroughly
4. ✅ Deploy to Play Store

---

**Quick Reference Card v1.0**  
Last Updated: February 26, 2026

