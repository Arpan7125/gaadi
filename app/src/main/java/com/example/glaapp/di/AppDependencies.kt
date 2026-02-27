package com.example.glaapp.di

import com.example.glaapp.data.api.RetrofitInstance
import com.example.glaapp.data.api.CarApiService
import com.example.glaapp.data.repository.CarRepository

/**
 * Dependency Injection object to manage app dependencies
 * In a larger project, consider using Hilt or Dagger for DI
 */
object AppDependencies {

    fun provideCarApiService(): CarApiService {
        return RetrofitInstance.apiService
    }

    fun provideCarRepository(): CarRepository {
        return CarRepository()
    }
}

