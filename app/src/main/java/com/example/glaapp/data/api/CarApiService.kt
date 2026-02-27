package com.example.glaapp.data.api

import com.example.glaapp.data.model.Car
import com.example.glaapp.data.model.CarsResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface CarApiService {

    @GET("/api/cars")
    suspend fun getAllCars(): CarsResponse

    @GET("/api/cars/{id}")
    suspend fun getCarById(@Path("id") id: Int): Car
}

