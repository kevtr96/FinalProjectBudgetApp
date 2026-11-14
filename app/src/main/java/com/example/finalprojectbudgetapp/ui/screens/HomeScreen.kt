package com.example.finalprojectbudgetapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.finalprojectbudgetapp.AppScreens
import com.example.finalprojectbudgetapp.data.Expense
import com.example.finalprojectbudgetapp.data.ExpensesViewModel
import java.text.NumberFormat
import java.util.Calendar

fun TotalExpenses(expenses: List<Expense>): String {
    var total = 0.0
    for (expense in expenses) {
        total += expense.amount!! / 100.0
    }
    return NumberFormat.getCurrencyInstance().format(total)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropDownMenu(
    homeScreenViewModel: HomeScreenViewModel,
    homeScreenUiState: HomeScreenUiState
) {
    val options = listOf("This month", "Year to date", "All time")
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
        value = homeScreenUiState.selected,
        onValueChange = {},
        readOnly = true,
        label = { Text("Filter") },
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        modifier = Modifier
            .menuAnchor()
            .size(width = 264.dp, height = 58.dp)
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        homeScreenViewModel.selectFilter(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    navController: NavController,
    homeScreenViewModel: HomeScreenViewModel,
    homeScreenUiState: HomeScreenUiState,
    expensesViewModel: ExpensesViewModel,
    allExpenses: List<Expense>
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Welcome to: Home Screen!",
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            border = BorderStroke(
                width = 2.dp,
                color = Color.Gray
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier.size(width = 264.dp, height = 40.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                var expenditure = ""
                val cal = Calendar.getInstance()
                val currentMonth = cal.get(Calendar.MONTH) + 1
                val currentYear = cal.get(Calendar.YEAR) % 100

                if (homeScreenUiState.selected == "This month") {
                    expensesViewModel.thisMonth(currentMonth, currentYear)
                    val expenses by expensesViewModel.expensesThisMonth.collectAsState()
                    expenditure = TotalExpenses(expenses)
                } else if (homeScreenUiState.selected == "Year to date") {
                    expensesViewModel.yearToDate(currentYear)
                    val expenses by expensesViewModel.expensesYearToDate.collectAsState()
                    expenditure = TotalExpenses(expenses)
                }  else if (homeScreenUiState.selected == "All time") {
                    expenditure = TotalExpenses(allExpenses)
                }

                Text(
                    text = "Total Expenditure: " + expenditure,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(all = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        DropDownMenu(
            homeScreenViewModel,
            homeScreenUiState
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { navController.navigate(AppScreens.DATA_ENTRY_SCREEN) }
        ) {
            Text("Go to Data Entry")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { navController.navigate(AppScreens.DATA_LIST_SCREEN) }
        ) {
            Text("Go to Data List")
        }
    }
}