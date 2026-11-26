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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.finalprojectbudgetapp.AppScreens
import com.example.finalprojectbudgetapp.auth.AuthViewModel
import com.example.finalprojectbudgetapp.data.Expense
import com.example.finalprojectbudgetapp.data.ExpensesViewModel
import com.example.finalprojectbudgetapp.ui.theme.CardBorderColor
import kotlin.math.exp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropDownMenu(
    homeScreenViewModel: HomeScreenViewModel,
    homeScreenUiState: HomeScreenUiState
) {
    ExposedDropdownMenuBox(
        expanded = homeScreenUiState.expanded,
        onExpandedChange = { homeScreenViewModel.expand(it) }
    ) {
        OutlinedTextField(
        value = homeScreenUiState.selected,
        onValueChange = {},
        readOnly = true,
        label = { Text("Filter") },
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = homeScreenUiState.expanded) },
        modifier = Modifier
            .menuAnchor()
            .size(width = 264.dp, height = 58.dp)
        )

        ExposedDropdownMenu(
            expanded = homeScreenUiState.expanded,
            onDismissRequest = { homeScreenViewModel.expand(false) }
        ) {
            Filters.asList().forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        homeScreenViewModel.selectFilter(option)
                        homeScreenViewModel.expand(false)
                    }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    homeScreenViewModel: HomeScreenViewModel,
    homeScreenUiState: HomeScreenUiState,
    expensesViewModel: ExpensesViewModel,
    monthExpenses: List<Expense>,
    ytdExpenses: List<Expense>,
    allExpenses: List<Expense>
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Welcome ${authViewModel.user?.email}!",
            textAlign = TextAlign.Center,
            fontStyle = FontStyle.Italic
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            border = BorderStroke(
                width = 2.dp,
                color = CardBorderColor
            ),
            modifier = Modifier.size(width = 264.dp, height = 40.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                val monthExpenses by expensesViewModel.thisMonth(authViewModel.user?.uid).collectAsState()
                val ytdExpenses by expensesViewModel.yearToDate(authViewModel.user?.uid).collectAsState()
                val allExpenses by expensesViewModel.expenses(authViewModel.user?.uid).collectAsState()
                Text(
                    text = "Total Expenses: " + homeScreenViewModel.getTotal(
                        monthExpenses,
                        ytdExpenses,
                        allExpenses
                    ),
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

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                authViewModel.signOut()
                navController.navigate(AppScreens.AUTH_FLOW)  {
                    popUpTo(AppScreens.MAIN_FLOW) { inclusive = true }
                }
            }
        ) {
            Text("Sign out")
        }
    }
}