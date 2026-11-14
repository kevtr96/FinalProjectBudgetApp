package com.example.finalprojectbudgetapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.finalprojectbudgetapp.AppScreens
import com.example.finalprojectbudgetapp.data.ExpensesViewModel

fun validateAmountEntry(amount: String): Int {
    var rawInput = amount.toDoubleOrNull()
    if (rawInput == null) { rawInput = 0.0 }
    var finalAmount = rawInput * 100.0
    return finalAmount.toInt()
}

@Composable
fun DataEntryField(
    labelText: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    TextField(
        label = { Text(labelText) },
        singleLine = true,
        value = value,
        onValueChange = onValueChange
    )
}

@Composable
fun DataEntryScreen(
    navController: NavController,
    dataEntryViewModel: DataEntryViewModel,
    dataEntryUiState: DataEntryUiState,
    expensesViewModel: ExpensesViewModel
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Welcome to: Data Entry Screen!",
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        DataEntryField(
            labelText = "Name:",
            value = dataEntryUiState.name,
            onValueChange = { dataEntryViewModel.updateNameFieldState(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        DataEntryField(
            labelText = "Amount:",
            value = dataEntryUiState.amount,
            onValueChange = { dataEntryViewModel.updateAmountFieldState(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        DataEntryField(
            labelText = "Description:",
            value = dataEntryUiState.description,
            onValueChange = { dataEntryViewModel.updateDescriptionFieldState(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        /**
         * TODO:
         * Field for date, use a split function to parse the day, month, year
         * */

        DataEntryField(
            labelText = "Date: (mm-dd-yy)",
            value = dataEntryUiState.date,
            onValueChange = { dataEntryViewModel.updateDateFieldState(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val dateProcessed = dataEntryUiState.date.split("-")

                expensesViewModel.addExpense(
                    name = dataEntryUiState.name,
                    amount = validateAmountEntry(dataEntryUiState.amount),
                    description = dataEntryUiState.description,
                    day = dateProcessed[1].toIntOrNull(), // WIP
                    month = dateProcessed[0].toIntOrNull(), // WIP
                    year = dateProcessed[2].toIntOrNull() // WIP
                )

                dataEntryViewModel.resetAllFields()
            }
        ) {
            Text("Submit")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { navController.navigate(AppScreens.HOME_SCREEN) }
        ) {
            Text("Go back")
        }
    }
}