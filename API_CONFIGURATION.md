/**
 * SAMPLE API CONFIGURATION AND MOCK DATA
 * 
 * Use this file as a reference to understand the expected API structure
 * and to configure your actual API endpoint.
 */

// ============================================
// EXPECTED API BASE URL
// ============================================
// Update the BASE_URL in RetrofitInstance.kt to point to your API:
// private const val BASE_URL = "https://your-api.com/"

// ============================================
// API ENDPOINTS REQUIRED
// ============================================

// 1. GET /api/cars
// Returns all cars
// Response Status: 200 OK
// Response Body:
/*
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
      "image": "https://api.example.com/images/tesla-model-s.jpg",
      "description": "High-performance electric sedan with 1020 HP",
      "mileage": "0 miles"
    },
    {
      "id": 2,
      "name": "3 Series",
      "brand": "BMW",
      "price": 49900.00,
      "year": 2024,
      "color": "Alpine White",
      "image": "https://api.example.com/images/bmw-3-series.jpg",
      "description": "Luxury compact sedan with advanced tech",
      "mileage": "5000 miles"
    },
    {
      "id": 3,
      "name": "Civic",
      "brand": "Honda",
      "price": 28900.00,
      "year": 2024,
      "color": "Sonic Pearl",
      "image": "https://api.example.com/images/honda-civic.jpg",
      "description": "Reliable compact car perfect for daily commuting",
      "mileage": "1200 miles"
    }
  ]
}
*/

// 2. GET /api/cars/{id}
// Returns a single car by ID
// Example: GET /api/cars/1
// Response Status: 200 OK
// Response Body:
/*
{
  "id": 1,
  "name": "Model S Plaid",
  "brand": "Tesla",
  "price": 94990.00,
  "year": 2024,
  "color": "Pearl White Multi-Coat",
  "image": "https://api.example.com/images/tesla-model-s.jpg",
  "description": "High-performance electric sedan with 1020 HP",
  "mileage": "0 miles"
}
*/

// ============================================
// SAMPLE MOCK DATA FOR LOCAL TESTING
// ============================================

object MockCarData {
    val sampleCars = """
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
              "image": "https://images.unsplash.com/photo-1560958089-b8a63dd52183?w=500",
              "description": "High-performance electric sedan with 1020 HP supercharging capability",
              "mileage": "0 miles"
            },
            {
              "id": 2,
              "name": "3 Series",
              "brand": "BMW",
              "price": 49900.00,
              "year": 2024,
              "color": "Alpine White",
              "image": "https://images.unsplash.com/photo-1617654112368-307921291f50?w=500",
              "description": "Luxury compact sedan with advanced driver assistance and premium interior",
              "mileage": "5000 miles"
            },
            {
              "id": 3,
              "name": "Civic",
              "brand": "Honda",
              "price": 28900.00,
              "year": 2024,
              "color": "Sonic Pearl",
              "image": "https://images.unsplash.com/photo-1580274455191-1c62238fa333?w=500",
              "description": "Reliable compact car with excellent fuel efficiency and practical design",
              "mileage": "1200 miles"
            },
            {
              "id": 4,
              "name": "Mustang GT",
              "brand": "Ford",
              "price": 47500.00,
              "year": 2024,
              "color": "Race Red",
              "image": "https://images.unsplash.com/photo-1494976866955-3277bae4ee4e?w=500",
              "description": "Iconic American muscle car with 480 HP 5.0L V8 engine",
              "mileage": "3500 miles"
            },
            {
              "id": 5,
              "name": "A4",
              "brand": "Audi",
              "price": 45000.00,
              "year": 2024,
              "color": "Glacier White",
              "image": "https://images.unsplash.com/photo-1606611013016-969c19d24e5f?w=500",
              "description": "Premium sedan with Audi's latest infotainment and safety features",
              "mileage": "2000 miles"
            },
            {
              "id": 6,
              "name": "Accord",
              "brand": "Honda",
              "price": 35800.00,
              "year": 2024,
              "color": "Sonic Gray",
              "image": "https://images.unsplash.com/photo-1621007947382-bb3c3994e3fb?w=500",
              "description": "Mid-size sedan known for reliability and comfortable driving experience",
              "mileage": "8500 miles"
            }
          ]
        }
    """.trimIndent()
}

// ============================================
// CURL EXAMPLES FOR TESTING
// ============================================

/*
// Test the GET /api/cars endpoint
curl -X GET "https://your-api.com/api/cars" \
  -H "Content-Type: application/json"

// Test the GET /api/cars/{id} endpoint
curl -X GET "https://your-api.com/api/cars/1" \
  -H "Content-Type: application/json"

// Example with authentication (if your API requires it)
curl -X GET "https://your-api.com/api/cars" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
*/

// ============================================
// POSTMAN COLLECTION EXAMPLE
// ============================================

/*
{
  "info": {
    "name": "Car Details API",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Get All Cars",
      "request": {
        "method": "GET",
        "url": {
          "raw": "{{base_url}}/api/cars",
          "protocol": "https",
          "host": ["example", "com"],
          "path": ["api", "cars"]
        }
      }
    },
    {
      "name": "Get Car by ID",
      "request": {
        "method": "GET",
        "url": {
          "raw": "{{base_url}}/api/cars/1",
          "protocol": "https",
          "host": ["example", "com"],
          "path": ["api", "cars", "1"]
        }
      }
    }
  ]
}
*/

