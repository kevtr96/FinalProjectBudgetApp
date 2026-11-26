package com.example.finalprojectbudgetapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.example.finalprojectbudgetapp.auth.AuthViewModel
import com.example.finalprojectbudgetapp.data.ExpensesViewModel
import com.example.finalprojectbudgetapp.ui.screens.AuthScreen
import com.example.finalprojectbudgetapp.ui.screens.DataEntryScreen
import com.example.finalprojectbudgetapp.ui.screens.DataEntryViewModel
import com.example.finalprojectbudgetapp.ui.screens.DataListScreen
import com.example.finalprojectbudgetapp.ui.screens.DataListViewModel
import com.example.finalprojectbudgetapp.ui.screens.EntryDetailsScreen
import com.example.finalprojectbudgetapp.ui.screens.HomeScreen
import com.example.finalprojectbudgetapp.ui.screens.HomeScreenViewModel
import com.example.finalprojectbudgetapp.ui.screens.SignUpScreen

object AppScreens {
    val AUTH_FLOW = "Auth Flow"
    val MAIN_FLOW = "Main Flow"
    val AUTH_SCREEN = "Auth Screen"
    val SIGNUP_SCREEN = "Signup Screen"
    val HOME_SCREEN = "Home Screen"
    val DATA_ENTRY_SCREEN = "Data Entry Screen"
    val DATA_LIST_SCREEN = "Data List Screen"
    val ENTRY_DETAILS_SCREEN = "EntryDetails/{expenseId}"

    fun entryDetails(id: Int) = "EntryDetails/$id"
}

@Composable
fun BudgetApp() {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = viewModel()
    val authScreenUiState by authViewModel.uiState.collectAsState()

    val homeScreenViewModel: HomeScreenViewModel = viewModel()
    val homeScreenUiState by homeScreenViewModel.uiState.collectAsState()

    val dataEntryViewModel: DataEntryViewModel = viewModel()
    val dataEntryUiState by dataEntryViewModel.uiState.collectAsState()

    val dataListViewModel: DataListViewModel = viewModel()
    val dataListUiState by dataListViewModel.uiState.collectAsState()

    val expensesViewModel: ExpensesViewModel = viewModel()
    val allExpenses by expensesViewModel.expenses.collectAsState()
    val monthExpenses by expensesViewModel.thisMonth.collectAsState()
    val ytdExpenses by expensesViewModel.yearToDate.collectAsState()

    NavHost(
        navController = navController,
        startDestination = AppScreens.AUTH_FLOW
    ) {
        navigation(
            startDestination = AppScreens.AUTH_SCREEN,
            route = AppScreens.AUTH_FLOW
        ) {
            composable(route = AppScreens.AUTH_SCREEN) {
                AuthScreen(
                    navController,
                    authViewModel,
                    expensesViewModel,
                    authScreenUiState
                )
            }
            composable(route = AppScreens.SIGNUP_SCREEN) {
                SignUpScreen(
                    navController,
                    authViewModel,
                    authScreenUiState
                )
            }
        }
        navigation (
            startDestination = AppScreens.HOME_SCREEN,
            route = AppScreens.MAIN_FLOW
        ) {
            composable(route = AppScreens.HOME_SCREEN) {
                HomeScreen(
                    navController,
                    authViewModel,
                    homeScreenViewModel,
                    homeScreenUiState,
                    expensesViewModel,
                    monthExpenses,
                    ytdExpenses,
                    allExpenses
                )
            }
            composable(route = AppScreens.DATA_ENTRY_SCREEN) {
                DataEntryScreen(
                    navController,
                    dataEntryViewModel,
                    dataEntryUiState,
                    expensesViewModel
                )
            }
            composable(route = AppScreens.DATA_LIST_SCREEN) {
                DataListScreen(
                    navController,
                    expensesViewModel,
                    dataListViewModel,
                    dataListUiState
                )
            }
            composable(
                route = AppScreens.ENTRY_DETAILS_SCREEN,
                arguments = listOf(navArgument("expenseId") { type = NavType.IntType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("expenseId") ?: 1
                EntryDetailsScreen(
                    navController,
                    id = id,
                    expensesViewModel
                )
            }
        }
    }
}