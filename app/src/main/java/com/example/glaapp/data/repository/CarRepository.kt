package com.example.glaapp.data.repository

import com.example.glaapp.data.api.MockCarData
import com.example.glaapp.data.api.RetrofitInstance
import com.example.glaapp.data.model.Car
import com.example.glaapp.data.model.CarsResponse

class CarRepository {

    private val apiService = RetrofitInstance.apiService

    suspend fun getAllCars(): Result<CarsResponse> {
        return try {
            val response = apiService.getAllCars()
            Result.success(response)
        } catch (e: Exception) {
            // Fallback to mock data if API fails
            // This allows testing the UI without a real API
            try {
                val mockData = MockCarData.getMockCarsResponse()
                Result.success(mockData)
            } catch (mockError: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getCarById(id: Int): Result<Car> {
        return try {
            val response = apiService.getCarById(id)
            Result.success(response)
        } catch (e: Exception) {
            // Fallback to mock data if API fails
            try {
                val mockCar = MockCarData.getMockCar(id)
                if (mockCar != null) {
                    Result.success(mockCar)
                } else {
                    Result.failure(Exception("Car not found"))
                }
            } catch (mockError: Exception) {
                Result.failure(e)
            }
        }
    }
}

