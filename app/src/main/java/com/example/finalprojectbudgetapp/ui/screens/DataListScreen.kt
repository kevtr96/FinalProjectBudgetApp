package com.example.finalprojectbudgetapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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

fun centsToDollars(cents: Int?): String {
    var output = 0.0
    if (cents != null) { output = cents / 100.0 }
    return NumberFormat.getCurrencyInstance().format(output)
}

@Composable
fun ExpenseCard(
    expense: Expense,
    expensesViewModel: ExpensesViewModel
) {
    Card (
        border = BorderStroke(
            width = 2.dp,
            color = Color.Gray
        ),
        onClick = {
            /* WIP: Temporary delete functionality */
            expensesViewModel.deleteExpense(expense)
        },
        modifier = Modifier
            .padding(all = 4.dp)
            .size(width = 296.dp, height = 80.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Text(
            text = "Name: " + expense.name,
            modifier = Modifier.padding(start = 8.dp, end = 8.dp)
        )
        Text(
            text = "Amount: " + centsToDollars(expense.amount),
            modifier = Modifier.padding(start = 8.dp, end = 8.dp)
        )
        Text(
            text = "Description: " + expense.description,
            modifier = Modifier.padding(start = 8.dp, end = 8.dp)
        )
    }
}

@Composable
fun DataListScreen(
    navController: NavController,
    expensesViewModel: ExpensesViewModel,
    //expenses: List<Expense>,
) {

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Welcome to: Data List Screen!",
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        /**
         * TODO:
         * Month and Year filter and implement functionality for a query like
         * SELECT * FROM expenses WHERE month == :month AND year == :year ORDER BY day DESC
         */
        expensesViewModel.filterExpenses(10, 26)
        val expenses by expensesViewModel.expensesFiltered.collectAsState()

        Card (
            border = BorderStroke(
                width = 2.dp,
                color = Color.Gray
            ),
            modifier = Modifier.size(width = 300.dp, height = 400.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            LazyColumn() {
                items(expenses) { expense ->
                    ExpenseCard(
                        expense,
                        expensesViewModel
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { expensesViewModel.deleteExpense() }
        ) {
            Text("Delete last entry")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { navController.navigate(AppScreens.HOME_SCREEN) }
        ) {
            Text("Go back")
        }
    }
}