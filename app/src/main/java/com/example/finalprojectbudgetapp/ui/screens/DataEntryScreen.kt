package com.example.finalprojectbudgetapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.finalprojectbudgetapp.AppScreens
import com.example.finalprojectbudgetapp.data.ExpensesViewModel
import com.example.finalprojectbudgetapp.ui.theme.ErrorTextColor
import com.example.finalprojectbudgetapp.ui.theme.PrimaryColor

@Composable
fun SubmittalMessage(isVisible: Boolean, isError: Boolean) {
    var textAlpha = 0.0f
    if (isVisible == true) {
        textAlpha = 1.0f
    }
    if (isError == true) {
        Text(
            text = "Please ensure all fields are valid!",
            textAlign = TextAlign.Center,
            fontStyle = FontStyle.Italic,
            color = ErrorTextColor,
            modifier = Modifier.alpha(textAlpha)
        )
    } else {
        Text(
            text = "Entry successfully submitted!",
            textAlign = TextAlign.Center,
            fontStyle = FontStyle.Italic,
            color = PrimaryColor,
            modifier = Modifier.alpha(textAlpha)
        )
    }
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
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        SubmittalMessage(
            isVisible = dataEntryUiState.isVisible,
            isError = dataEntryUiState.isError
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Enter an expense:",
            textAlign = TextAlign.Center,
            fontStyle = FontStyle.Italic,
        )

        Spacer(modifier = Modifier.height(8.dp))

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

        DataEntryField(
            labelText = "Date: (mm-dd-yy)",
            value = dataEntryUiState.date,
            onValueChange = { dataEntryViewModel.updateDateFieldState(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (
                    dataEntryUiState.name == "" ||
                    dataEntryUiState.date == "" ||
                    dataEntryUiState.amount == ""
                ) {
                    dataEntryViewModel.updateErrorStatus(true)
                    dataEntryViewModel.updateVisibilityStatus(true)
                } else {
                    val dateProcessed = dataEntryUiState.date.split("-")
                    expensesViewModel.addExpense(
                        name = dataEntryUiState.name,
                        amount = dataEntryUiState.amountValidated(),
                        description = dataEntryUiState.description,
                        day = dateProcessed[1].toIntOrNull(),
                        month = dateProcessed[0].toIntOrNull(),
                        year = dateProcessed[2].toIntOrNull()
                    )
                    dataEntryViewModel.updateErrorStatus(false)
                    dataEntryViewModel.updateVisibilityStatus(true)
                    dataEntryViewModel.resetAllFields()
                }
            }
        ) {
            Text("Submit")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                navController.navigate(AppScreens.HOME_SCREEN)
                dataEntryViewModel.updateVisibilityStatus(false)
                dataEntryViewModel.updateErrorStatus(false)
            }
        ) {
            Text("Go back")
        }
    }
}