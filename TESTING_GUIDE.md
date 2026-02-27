# Testing Guide - Car Details App

## 🧪 Testing Your Application

This guide will help you test the Car Details app with different approaches.

---

## Option 1: Using Your Own API

### Prerequisites
- Your API endpoint accessible via HTTPS
- API returns data in the expected format

### Steps

1. **Update BASE_URL in RetrofitInstance.kt**
   ```kotlin
   private const val BASE_URL = "https://your-api.com/"
   ```

2. **Verify API Endpoints**
   
   **GET /api/cars**
   ```bash
   curl -X GET "https://your-api.com/api/cars" \
     -H "Content-Type: application/json"
   ```
   
   Expected response:
   ```json
   {
     "success": true,
     "cars": [
       {
         "id": 1,
         "name": "Model S",
         "brand": "Tesla",
         "price": 79990,
         "year": 2024,
         "color": "White",
         "image": "https://...",
         "description": "...",
         "mileage": "0"
       }
     ]
   }
   ```

3. **Build and Run**
   ```bash
   ./gradlew build
   ./gradlew installDebug
   ```

4. **Monitor Logcat**
   ```bash
   adb logcat | grep okhttp
   ```

---

## Option 2: Using json-server (Mock API)

### Prerequisites
- Node.js installed
- json-server package

### Setup

1. **Install json-server**
   ```bash
   npm install -g json-server
   ```

2. **Create db.json file**
   ```json
   {
     "cars": [
       {
         "id": 1,
         "name": "Model S Plaid",
         "brand": "Tesla",
         "price": 94990,
         "year": 2024,
         "color": "Pearl White",
         "image": "https://images.unsplash.com/photo-1560958089-b8a63dd52183?w=500",
         "description": "High-performance electric sedan",
         "mileage": "0 miles"
       },
       {
         "id": 2,
         "name": "3 Series",
         "brand": "BMW",
         "price": 49900,
         "year": 2024,
         "color": "Alpine White",
         "image": "https://images.unsplash.com/photo-1617654112368-307921291f50?w=500",
         "description": "Luxury compact sedan",
         "mileage": "5000 miles"
       },
       {
         "id": 3,
         "name": "Civic",
         "brand": "Honda",
         "price": 28900,
         "year": 2024,
         "color": "Sonic Pearl",
         "image": "https://images.unsplash.com/photo-1580274455191-1c62238fa333?w=500",
         "description": "Reliable compact car",
         "mileage": "1200 miles"
       }
     ]
   }
   ```

3. **Start json-server**
   ```bash
   json-server --watch db.json --port 3000
   ```

4. **Get Your Computer IP**
   - Windows: `ipconfig` (look for IPv4 Address)
   - Mac/Linux: `ifconfig` (look for inet address)
   
   Example: `192.168.1.100`

5. **Update RetrofitInstance.kt**
   ```kotlin
   private const val BASE_URL = "http://192.168.1.100:3000/"
   ```

6. **Update AndroidManifest.xml**
   Add for local testing (not for production!):
   ```xml
   <domain-config cleartextTrafficPermitted="true">
       <domain includeSubdomains="true">192.168.1.100</domain>
   </domain-config>
   ```

7. **Build and Run**
   ```bash
   ./gradlew installDebug
   ```

### Test Endpoints

```bash
# Get all cars
curl http://localhost:3000/cars

# Get single car
curl http://localhost:3000/cars/1
```

---

## Option 3: Using MockServer

### Setup

1. **Install MockServer**
   ```bash
   npm install -g @mockserver/mockserver
   ```

2. **Start MockServer**
   ```bash
   mockserver -p 8080
   ```

3. **Create Expectations via cURL**
   ```bash
   curl -X PUT "http://localhost:1080/mockserver/expectation" \
     -H "Content-Type: application/json" \
     -d '{
       "httpRequest": {
         "method": "GET",
         "path": "/api/cars"
       },
       "httpResponse": {
         "statusCode": 200,
         "body": {
           "string": "{\"success\":true,\"cars\":[...]}"
         }
       }
     }'
   ```

4. **Update BASE_URL**
   ```kotlin
   private const val BASE_URL = "http://your-computer-ip:8080/"
   ```

---

## Option 4: Using Postman Mock Server

### Steps

1. Create a Postman collection with:
   - GET /api/cars request
   - Sample response

2. Enable Mock Server in Postman

3. Get the mock server URL

4. Update BASE_URL:
   ```kotlin
   private const val BASE_URL = "https://your-postman-mock-url/"
   ```

---

## Testing Checklist

### Unit Tests

Create test file: `app/src/test/java/com/example/glaapp/CarRepositoryTest.kt`

```kotlin
import org.junit.Test
import kotlinx.coroutines.test.runTest

class CarRepositoryTest {
    
    @Test
    fun testFetchCarsSuccess() = runTest {
        // Test successful car fetch
    }
    
    @Test
    fun testFetchCarsError() = runTest {
        // Test error handling
    }
}
```

### Integration Tests

Create test file: `app/src/androidTest/java/com/example/glaapp/CarListScreenTest.kt`

```kotlin
import androidx.compose.ui.test.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CarListScreenTest {
    
    @Test
    fun testCarListDisplaysLoading() {
        // Test loading state
    }
    
    @Test
    fun testCarListDisplaysCars() {
        // Test success state
    }
}
```

---

## Network Testing Scenarios

### Scenario 1: Normal Operation
1. Start app
2. Loading indicator appears
3. Cars load
4. Images display
5. ✅ Success

### Scenario 2: Network Error
1. Start app with WiFi on
2. Disable WiFi
3. Tap retry
4. Error message appears
5. ✅ Error handling works

### Scenario 3: Slow Network
1. Set network to slow (Android Emulator Settings)
2. Start app
3. Loading indicator appears longer
4. Cars eventually load
5. ✅ Timeout doesn't trigger

### Scenario 4: Invalid API
1. Set BASE_URL to invalid address
2. Start app
3. Error message appears immediately
4. Tap retry
5. ✅ Error handling works

### Scenario 5: Invalid JSON
1. API returns malformed JSON
2. Start app
3. Error message appears
4. ✅ JSON parsing error handled

---

## Performance Testing

### Monitor Network Activity

```bash
adb logcat | grep okhttp
```

Expected logs:
```
okhttp: --> GET /api/cars http/1.1
okhttp: --> END GET
okhttp: <-- 200 OK
okhttp: [JSON response body...]
okhttp: <-- END HTTP
```

### Check Memory Usage

```bash
adb shell dumpsys meminfo | grep glaapp
```

### Test Large Datasets

Update db.json with 1000+ cars and test:
- Scroll performance
- Memory usage
- Image loading

---

## Debugging Tips

### Enable All Logging

In RetrofitInstance.kt:
```kotlin
val loggingInterceptor = HttpLoggingInterceptor().apply {
    level = HttpLoggingInterceptor.Level.BODY
}
```

### View Full HTTP Exchange

Logcat output:
```
--> GET /api/cars http/1.1
Host: api.example.com
Content-Type: application/json
--> END GET
<-- 200 OK (1234ms)
Content-Type: application/json
Content-Length: 5678
{"success":true,"cars":[...]}
<-- END HTTP
```

### Check Device Network

```bash
adb shell settings list global | grep wifi
adb shell settings list global | grep mobile
```

---

## Common Testing Issues

### Issue: "Connection refused"
**Solution:**
- Verify BASE_URL is correct
- Check API server is running
- For local testing, use computer IP not localhost
- Check firewall allows the port

### Issue: "Certificate error"
**Solution:**
- Use HTTPS URLs
- For local testing, update network security config
- Check certificate validity

### Issue: "Timeout"
**Solution:**
- Check network connectivity
- Verify API server is responsive
- Increase timeout in RetrofitInstance if needed

### Issue: "JSON parse error"
**Solution:**
- Check JSON format in API response
- Verify field names match @SerializedName
- Use lenient mode in Gson (already enabled)

---

## CI/CD Testing

### GitHub Actions Example

Create `.github/workflows/test.yml`:

```yaml
name: Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    
    steps:
      - uses: actions/checkout@v3
      
      - name: Setup JDK
        uses: actions/setup-java@v3
        with:
          java-version: '11'
      
      - name: Build
        run: ./gradlew build
      
      - name: Unit Tests
        run: ./gradlew test
      
      - name: Lint
        run: ./gradlew lint
```

---

## Test Automation

### UI Testing with Compose

```kotlin
@get:Rule
val composeTestRule = createComposeRule()

@Test
fun testCarListLoading() {
    composeTestRule.setContent {
        CarListScreen()
    }
    
    composeTestRule.onNodeWithTag("loadingIndicator")
        .assertIsDisplayed()
}
```

---

## Final Verification Checklist

Before deploying:

- [ ] API endpoint is correct
- [ ] All required fields in Car model
- [ ] Images load successfully
- [ ] Error handling works
- [ ] Retry functionality works
- [ ] No ANR (Application Not Responding)
- [ ] No memory leaks
- [ ] Network logs show correct requests
- [ ] UI renders correctly
- [ ] Images cache properly

---

## Production Checklist

Before releasing:

- [ ] Remove detailed logging
- [ ] Set correct API endpoint
- [ ] Test with real API
- [ ] Implement certificate pinning
- [ ] Add error analytics
- [ ] Test on multiple devices
- [ ] Test on multiple Android versions
- [ ] Test with different network speeds
- [ ] Performance optimization done
- [ ] Security review completed

---

**Happy Testing! 🧪**

