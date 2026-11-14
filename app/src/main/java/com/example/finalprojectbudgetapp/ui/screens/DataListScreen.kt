package com.example.finalprojectbudgetapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.finalprojectbudgetapp.AppScreens
import com.example.finalprojectbudgetapp.data.Expense
import com.example.finalprojectbudgetapp.data.ExpensesViewModel
import com.example.finalprojectbudgetapp.ui.theme.CardBorderColor
import com.example.finalprojectbudgetapp.ui.theme.EnterMonthAndYearTextColor

@Composable
fun DataEntryFieldSmall(
    labelText: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    TextField(
        label = { Text(text = labelText, style = TextStyle(fontSize = 14.sp)) },
        singleLine = true,
        value = value,
        onValueChange = onValueChange,
        textStyle = TextStyle(fontSize = 14.sp),
        modifier = Modifier
            .size(height = 54.dp, width = 140.dp)
            .padding(4.dp)
    )
}

@Composable
fun ExpenseCard(
    expense: Expense,
    navController: NavController,
) {
    Card (
        border = BorderStroke(
            width = 2.dp,
            color = CardBorderColor
        ),
        onClick = {
            navController.navigate(AppScreens.entryDetails(expense.id))
        },
        modifier = Modifier
            .padding(all = 4.dp)
            .size(width = 296.dp, height = 80.dp)
    ) {
        Text(
            text = "Name: " + expense.name,
            modifier = Modifier.padding(start = 8.dp, end = 8.dp)
        )
        Text(
            text = "Amount: " + expense.amountInDollars(),
            modifier = Modifier.padding(start = 8.dp, end = 8.dp)
        )
        Text(
            text = "Date: " + expense.month + "-" + expense.day + "-" + expense.year,
            modifier = Modifier.padding(start = 8.dp, end = 8.dp)
        )
    }
}

@Composable
fun DataListScreen(
    navController: NavController,
    expensesViewModel: ExpensesViewModel,
    dataListViewModel: DataListViewModel,
    dataListUiState: DataListUiState
) {

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Card (
            border = BorderStroke(
                width = 2.dp,
                color = CardBorderColor
            ),
            modifier = Modifier.size(width = 300.dp, height = 58.dp)
        ) {
            Box(
                modifier = Modifier.size(width = 300.dp, height = 58.dp),
                contentAlignment = Alignment.Center
            ) {
                Row() {
                    DataEntryFieldSmall(
                        labelText = "Month: (mm)",
                        value = dataListUiState.month,
                        onValueChange = { dataListViewModel.updateMonthFieldState(it) }
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    DataEntryFieldSmall(
                        labelText = "Year: (yy)",
                        value = dataListUiState.year,
                        onValueChange = { dataListViewModel.updateYearFieldState(it) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        expensesViewModel.filterExpenses(
            month = dataListUiState.month.toIntOrNull(),
            year = dataListUiState.year.toIntOrNull()
        )
        val expenses by expensesViewModel.expensesFiltered.collectAsState()

        Card (
            border = BorderStroke(
                width = 2.dp,
                color = CardBorderColor
            ),
            modifier = Modifier.size(width = 300.dp, height = 400.dp)
        ) {
            if (dataListUiState.month == "" || dataListUiState.year == "") {
                Text(
                    text = "Enter a month and year to see results!",
                    textAlign = TextAlign.Center,
                    fontStyle = FontStyle.Italic,
                    color = EnterMonthAndYearTextColor,
                    modifier = Modifier.padding(all = 8.dp)
                )
            } else {
                LazyColumn() {
                    items(expenses) { expense ->
                        ExpenseCard(
                            expense,
                            navController
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { navController.navigate(AppScreens.HOME_SCREEN) }
        ) {
            Text("Go back")
        }
    }
}