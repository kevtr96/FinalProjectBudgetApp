package com.example.finalprojectbudgetapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.finalprojectbudgetapp.AppScreens
import com.example.finalprojectbudgetapp.auth.AuthScreenUiState
import com.example.finalprojectbudgetapp.auth.AuthViewModel
import com.example.finalprojectbudgetapp.ui.theme.ErrorTextColor
import com.example.finalprojectbudgetapp.ui.theme.PrimaryColor

@Composable
fun SignUpStatusMessage(isVisible: Boolean, isError: Boolean) {
    var textAlpha = 0.0f
    if (isVisible == true) {
        textAlpha = 1.0f
    }
    if (isError == true) {
        Text(
            text = "Sign up failed, please check your info!",
            textAlign = TextAlign.Left,
            fontStyle = FontStyle.Italic,
            color = ErrorTextColor,
            modifier = Modifier
                .alpha(textAlpha)
                .padding(start = 38.dp)
                .fillMaxWidth()
        )
    } else {
        Text(
            text = "Account successfully created!",
            textAlign = TextAlign.Left,
            fontStyle = FontStyle.Italic,
            color = PrimaryColor,
            modifier = Modifier
                .alpha(textAlpha)
                .padding(start = 38.dp)
                .fillMaxWidth()
        )
    }
}

@Composable
fun SignUpScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    authScreenUiState: AuthScreenUiState
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        //Text(authScreenUiState.resultMessage) // debug
        SignUpStatusMessage(
            authScreenUiState.isVisible,
            authScreenUiState.isError
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Create an account:",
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

        PasswordEntryField(
            labelText = "Re-enter password:",
            value = authScreenUiState.passwordConfirmation,
            onValueChange = {
                authViewModel.updatePasswordConfirmationFieldState(it)
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (
                    authScreenUiState.password == authScreenUiState.passwordConfirmation &&
                    authScreenUiState.email != "" &&
                    authScreenUiState.password != "" &&
                    authScreenUiState.passwordConfirmation != ""
                ) {
                    authViewModel.signUp(
                        email = authScreenUiState.email,
                        password = authScreenUiState.password

                    ) {
                        authViewModel.clearAllFieldStates()
                        /* TODO:
                            this should be statusIsSuccess() in AuthViewModel or something
                         */
                        authViewModel.updateVisibilityStatus(true)
                        authViewModel.updateErrorStatus(false)
                    }
                } else {
                    /* TODO: statusIsError() in AuthViewModel */
                    authViewModel.updateVisibilityStatus(true)
                    authViewModel.updateErrorStatus(true)
                }
            }
        ) {
            Text("Sign up")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                navController.navigate(AppScreens.AUTH_FLOW)
                /* TODO: statusReset() in AuthViewModel */
                authViewModel.updateVisibilityStatus(false)
                authViewModel.updateErrorStatus(false)
            }
        ) {
            Text("Back")
        }
    }
}