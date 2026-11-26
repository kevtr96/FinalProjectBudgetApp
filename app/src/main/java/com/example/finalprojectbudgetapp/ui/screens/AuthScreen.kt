package com.example.finalprojectbudgetapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.estimateAnimationDurationMillis
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.runtime.LaunchedEffect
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
import kotlinx.coroutines.delay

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
fun Title(
    authScreenUiState: AuthScreenUiState
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedVisibility(
            visible = authScreenUiState.titleTextVisible1,
            enter = fadeIn(animationSpec = tween(durationMillis = 750))
        ) {
            Text(
                text = "Simple",
                textAlign = TextAlign.Left,
                fontSize = 48.sp,
                modifier = Modifier
                    .padding(start = 32.dp, bottom = 2.dp)
                    .fillMaxWidth()
            )
        }
        AnimatedVisibility(
            visible = authScreenUiState.titleTextVisible2,
            enter = fadeIn(animationSpec = tween(durationMillis = 750))
        ) {
            Text(
                text = "Expense",
                textAlign = TextAlign.Left,
                fontSize = 48.sp,
                modifier = Modifier
                    .padding(start = 32.dp, bottom = 2.dp)
                    .fillMaxWidth()
            )
        }
        AnimatedVisibility(
            visible = authScreenUiState.titleTextVisible3,
            enter = fadeIn(animationSpec = tween(durationMillis = 750))
        ) {
            Text(
                text = "Tracker.",
                textAlign = TextAlign.Left,
                fontStyle = FontStyle.Italic,
                fontSize = 48.sp,
                modifier = Modifier
                    .padding(start = 32.dp, bottom = 16.dp)
                    .fillMaxWidth()
            )
        }
    }
}

@Composable
fun MainContent(
    navController: NavController,
    authViewModel: AuthViewModel,
    authScreenUiState: AuthScreenUiState
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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
                            navController.navigate(AppScreens.MAIN_FLOW) {
                                popUpTo(AppScreens.AUTH_FLOW) { inclusive = true }
                            }
                            authViewModel.statusIsSuccessAuth()
                        },
                        onFail = {
                            authViewModel.statusIsErrorAuth()
                        }
                    )
                    authViewModel.clearAllFieldStates()
                } else {
                    authViewModel.statusIsErrorAuth()
                }
            }
        ) {
            Text("Sign in")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                navController.navigate(AppScreens.SIGNUP_SCREEN) /*{
                    popUpTo(AppScreens.AUTH_SCREEN) { inclusive = true }
                }*/
                authViewModel.statusResetAuth()
                authViewModel.statusResetSignUp()
            }
        ) {
            Text("Sign up")
        }
    }
}

@Composable
fun IntroAnimation(
    authViewModel: AuthViewModel
) {
    LaunchedEffect(Unit) {
        delay(500)
        authViewModel.updateVisibilityTitle1(true)
        authViewModel.updateVisibilityTitle2(true)
        authViewModel.updateVisibilityTitle3(true)
        authViewModel.updateVisibilityMain(true)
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
        Title(authScreenUiState)
        //Text(authScreenUiState.resultMessage) // debug

        SignInStatusMessage(
            authScreenUiState.isVisibleAuth,
            authScreenUiState.isErrorAuth
        )

        Spacer(modifier = Modifier.height(8.dp))

        AnimatedVisibility(
            visible = authScreenUiState.mainContentVisible,
            enter = fadeIn(animationSpec = tween(durationMillis = 750))
        ) {
            MainContent(
                navController,
                authViewModel,
                authScreenUiState
            )
        }

        IntroAnimation(authViewModel)
    }
}