package com.example.finalprojectbudgetapp.ui.screens

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DataEntryUiState(
    var isVisible: Boolean = false,
    var isError: Boolean = false,
    var name: String = "",
    var amount: String = "",
    var description: String = "",
    var date: String = ""
) {
    fun amountValidated(): Int {
        var rawInput = this.amount.toDoubleOrNull()
        if (rawInput == null) { rawInput = 0.0 }
        var finalAmount = rawInput * 100.0
        return finalAmount.toInt()
    }
}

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

    fun updateDateFieldState(entry: String) {
        _uiState.update { currentState ->
            currentState.copy(
                date = entry
            )
        }
    }

    fun updateVisibilityStatus(status: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                isVisible = status
            )
        }
    }

    fun updateErrorStatus(status: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                isError = status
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

    fun uiStateFullReset() {
        uiState.value.isVisible = false
        uiState.value.isError = false
        uiState.value.name = ""
        uiState.value.amount = ""
        uiState.value.description = ""
        uiState.value.date = ""
    }
}