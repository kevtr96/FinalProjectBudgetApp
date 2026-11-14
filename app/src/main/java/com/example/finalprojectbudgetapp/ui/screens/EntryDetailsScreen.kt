package com.example.finalprojectbudgetapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import com.example.finalprojectbudgetapp.data.ExpensesViewModel

/**
 * Notes:
 * Review 'Navigation_Part2.pptx' and figure out how to implement this screen!
 */

@Composable
fun EntryDetailsScreen(
    navController: NavController,
    expense: Expense,
    expensesViewModel: ExpensesViewModel
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Welcome to: Entry Details Screen!",
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card (
            border = BorderStroke(
                width = 2.dp,
                color = Color.Gray
            ),
            modifier = Modifier.padding(all = 4.dp)
        ) {
            Text(
                text = "Name: " + expense.name,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
            )
            Text(
                text = "Amount: $" + expense.amount.toString(),
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
            )
            Text(
                text = "Description: " + expense.description,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { expensesViewModel.deleteExpense(expense) }
        ) {
            Text("Delete entry")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { navController.navigate(AppScreens.DATA_LIST_SCREEN) }
        ) {
            Text("Go back")
        }
    }
}