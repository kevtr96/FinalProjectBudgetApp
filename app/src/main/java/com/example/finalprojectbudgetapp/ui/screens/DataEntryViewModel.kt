package com.example.finalprojectbudgetapp.ui.screens

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DataEntryUiState(
    var name: String = "",
    var amount: String = "",
    var description: String = "",
    var date: String = ""
)

class DataEntryViewModel: ViewModel() {
    private val _uiState = MutableStateFlow(DataEntryUiState())
    val uiState: StateFlow<DataEntryUiState> = _uiState.asStateFlow()

    fun updateNameFieldState(entry: String) {
        _uiState.update { currentState ->
            currentState.copy(
                name = entry
            )
        }
    }

    fun updateAmountFieldState(entry: String) {
        _uiState.update { currentState ->
            currentState.copy(
                amount = entry
            )
        }
    }

    fun updateDescriptionFieldState(entry: String) {
        _uiState.update { currentState ->
            currentState.copy(
                description = entry
            )
        }
    }

    /**
     * TODO:
     * update functions for day, month, year fields
     */

    fun updateDateFieldState(entry: String) {
        _uiState.update { currentState ->
            currentState.copy(
                date = entry
            )
        }
    }

    fun resetAllFields() {
        _uiState.update { currentState ->
            currentState.copy(
                name = "",
                amount = "",
                description = "",
                date = ""
            )
        }
    }
}