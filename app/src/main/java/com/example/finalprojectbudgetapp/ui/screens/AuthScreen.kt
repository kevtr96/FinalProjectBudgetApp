package com.example.finalprojectbudgetapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.finalprojectbudgetapp.AppScreens
import com.example.finalprojectbudgetapp.auth.AuthScreenUiState
import com.example.finalprojectbudgetapp.auth.AuthViewModel
import com.example.finalprojectbudgetapp.ui.theme.ErrorTextColor
import com.example.finalprojectbudgetapp.ui.theme.PrimaryColor

@Composable
fun PasswordEntryField(
    labelText: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    TextField(
        label = { Text(labelText) },
        singleLine = true,
        value = value,
        onValueChange = onValueChange,
        visualTransformation = PasswordVisualTransformation()
    )
}

@Composable
fun SignInStatusMessage(isVisible: Boolean, isError: Boolean) {
    var textAlpha = 0.0f
    if (isVisible == true) {
        textAlpha = 1.0f
    }
    if (isError == true) {
        Text(
            text = "Sign in failed, please check your info!",
            textAlign = TextAlign.Left,
            fontStyle = FontStyle.Italic,
            color = ErrorTextColor,
            modifier = Modifier
                .alpha(textAlpha)
                .padding(start = 38.dp)
                .fillMaxWidth()
        )
    }
}

@Composable
fun AuthScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    authScreenUiState: AuthScreenUiState
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        /* TODO: look into 'AnimatedVisibility' */
        Text(
            text = "Simple",
            textAlign = TextAlign.Left,
            fontSize = 48.sp,
            modifier = Modifier
                .padding(start = 32.dp, bottom = 2.dp)
                .fillMaxWidth()
        )
        Text(
            text = "Expense",
            textAlign = TextAlign.Left,
            fontSize = 48.sp,
            modifier = Modifier
                .padding(start = 32.dp, bottom = 2.dp)
                .fillMaxWidth()
        )
        Text(
            text = "Tracker.",
            textAlign = TextAlign.Left,
            fontStyle = FontStyle.Italic,
            fontSize = 48.sp,
            modifier = Modifier
                .padding(start = 32.dp, bottom = 16.dp)
                .fillMaxWidth()
        )
        //Text(authScreenUiState.resultMessage) // debug

        SignInStatusMessage(
            authScreenUiState.isVisible,
            authScreenUiState.isError
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Welcome, please sign in:",
            textAlign = TextAlign.Left,
            fontStyle = FontStyle.Italic,
            modifier = Modifier
                .padding(start = 38.dp)
                .fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        DataEntryField(
            labelText = "E-Mail:",
            value = authScreenUiState.email,
            onValueChange = { authViewModel.updateEmailFieldState(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        PasswordEntryField(
            labelText = "Password:",
            value = authScreenUiState.password,
            onValueChange = {
                authViewModel.updatePasswordFieldState(it)
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (
                    authScreenUiState.email != "" &&
                    authScreenUiState.password != ""
                ) {
                    authViewModel.signIn(
                        email = authScreenUiState.email,
                        password = authScreenUiState.password,
                        onSuccess = {
                            navController.navigate(AppScreens.MAIN_FLOW)
                            /* TODO: statusIsSuccess() in AuthViewModel */
                            authViewModel.updateVisibilityStatus(false)
                            authViewModel.updateErrorStatus(false)
                        },
                        onFail = {
                            /* TODO: statusIsError() in AuthViewModel */
                            authViewModel.updateVisibilityStatus(true)
                            authViewModel.updateErrorStatus(true)
                        }
                    )
                    authViewModel.clearAllFieldStates()
                } else {
                    /* TODO: statusIsError() in AuthViewModel */
                    authViewModel.updateVisibilityStatus(true)
                    authViewModel.updateErrorStatus(true)
                }
            }
        ) {
            Text("Sign in")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                navController.navigate(AppScreens.SIGNUP_SCREEN)
                /* TODO: statusReset() in AuthViewModel,
                    also look into implementing similar
                    in the DataEntryScreen */
                authViewModel.updateVisibilityStatus(false)
                authViewModel.updateErrorStatus(false)
            }
        ) {
            Text("Sign up")
        }
    }

    /* TODO: address the navigation stack loophole,
        with popupto(), see pptx navigation lecture slides */
}