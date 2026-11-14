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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.finalprojectbudgetapp.AppScreens
import com.example.finalprojectbudgetapp.data.Expense
import java.text.NumberFormat

fun TotalExpenses(expenses: List<Expense>): String {
    var total = 0.0
    for (expense in expenses) {
        total += expense.amount!! / 100.0
    }
    return NumberFormat.getCurrencyInstance().format(total)
}

@Composable
fun HomeScreen(
    navController: NavController,
    expenses: List<Expense>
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

        /**
         * TODO:
         * Implement functionality to display the total for the current month
         * Research date time functionalities to get current date
         */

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
                Text(
                    text = "Total Expenditure: " + TotalExpenses(expenses),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(all = 4.dp)
                )
            }
        }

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