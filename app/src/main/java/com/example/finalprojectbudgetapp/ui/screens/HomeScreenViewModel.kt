package com.example.finalprojectbudgetapp.ui.screens

import androidx.lifecycle.ViewModel
import com.example.finalprojectbudgetapp.data.Expense
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.NumberFormat

object Filters {
    val MONTH = "This month"
    val YTD = "Year to date"
    val ALL = "All time"

    fun asList(): List<String> {
        return listOf(MONTH, YTD, ALL)
    }
}

data class HomeScreenUiState(
    var expanded: Boolean = false,
    var selected: String = Filters.MONTH,
)

class HomeScreenViewModel: ViewModel() {
    private val _uiState = MutableStateFlow(HomeScreenUiState())
    val uiState: StateFlow<HomeScreenUiState> = _uiState.asStateFlow()

    fun selectFilter(entry: String) {
        _uiState.update { currentState ->
            currentState.copy(
                selected = entry
            )
        }
    }

    fun expand(expand: Boolean) {
        _uiState.update { currentState ->
            currentState.copy (
                expanded = expand
            )
        }
    }

    fun totalExpenses(expenses: List<Expense>): String {
        var total = 0.0
        for (expense in expenses) {
            total += expense.amount!! / 100.0
        }
        return NumberFormat.getCurrencyInstance().format(total)
    }

    fun getTotal(
        monthExpenses: List<Expense>,
        ytdExpenses: List<Expense>,
        allExpenses: List<Expense>
    ): String {
        if (uiState.value.selected == Filters.MONTH) {
            return totalExpenses(monthExpenses)
        } else if (uiState.value.selected == Filters.YTD) {
            return totalExpenses(ytdExpenses)
        } else if (uiState.value.selected == Filters.ALL) {
            return totalExpenses(allExpenses)
        } else {
            return "0"
        }
    }

    fun uiStateFullReset() {
        uiState.value.expanded = false
        uiState.value.selected = Filters.MONTH
    }
}