package com.example.glaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.glaapp.data.model.Car
import com.example.glaapp.data.repository.CarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class CarListUiState {
    object Loading : CarListUiState()
    data class Success(val cars: List<Car>) : CarListUiState()
    data class Error(val message: String) : CarListUiState()
}

class CarListViewModel : ViewModel() {

    private val repository = CarRepository()

    private val _uiState = MutableStateFlow<CarListUiState>(CarListUiState.Loading)
    val uiState: StateFlow<CarListUiState> = _uiState.asStateFlow()

    init {
        fetchCars()
    }

    private fun fetchCars() {
        viewModelScope.launch {
            try {
                _uiState.value = CarListUiState.Loading
                val result = repository.getAllCars()
                result.onSuccess { response ->
                    _uiState.value = CarListUiState.Success(response.cars)
                }
                result.onFailure { exception ->
                    _uiState.value = CarListUiState.Error(
                        exception.message ?: "Unknown error occurred"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = CarListUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun retry() {
        fetchCars()
    }
}

