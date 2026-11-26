package com.example.finalprojectbudgetapp.ui.screens

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DataListUiState(
    var month: String = "",
    var year: String = ""
)

class DataListViewModel: ViewModel() {
    private val _uiState = MutableStateFlow(DataListUiState())
    val uiState: StateFlow<DataListUiState> = _uiState.asStateFlow()

    fun updateMonthFieldState(entry: String) {
        _uiState.update { currentState ->
            currentState.copy(
                month = entry
            )
        }
    }

    fun updateYearFieldState(entry: String) {
        _uiState.update { currentState ->
            currentState.copy(
                year = entry
            )
        }
    }

    fun uiStateFullReset() {
        uiState.value.month = ""
        uiState.value.year = ""
    }
}