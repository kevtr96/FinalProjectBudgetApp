package com.example.finalprojectbudgetapp.auth

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AuthScreenUiState(
    var email: String = "",
    var password: String = "",
    val passwordConfirmation: String = "",
    val isError: Boolean = false,
    val isVisible: Boolean = false
    //var resultMessage: String = "No result" // debug
)

class AuthViewModel: ViewModel() {
    private val _uiState = MutableStateFlow(AuthScreenUiState())
    val uiState: StateFlow<AuthScreenUiState> = _uiState.asStateFlow()
    val auth = FirebaseAuth.getInstance()
    var user = auth.currentUser

    fun signIn(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onFail: () -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                user = auth.currentUser
                onSuccess()
                //updateResultMessageState("Sign in success.") // debug
            }
            .addOnFailureListener {
                onFail()
                //updateResultMessageState("Sign in failed. ${uiState.value.password}") // debug
            }
    }
    fun signUp(
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                user = auth.currentUser
                onSuccess()
                //updateResultMessageState("Account creation successful.") // debug
            }
            .addOnSuccessListener {
                //updateResultMessageState("Account creation failed.") // debug
            }
    }
    fun signOut() {
        auth.signOut()
    }
    fun updateEmailFieldState(entry: String) {
        _uiState.update { currentState ->
            currentState.copy(
                email = entry
            )
        }
    }
    fun updatePasswordFieldState(entry: String) {
        _uiState.update { currentState ->
            currentState.copy(
                password = entry
            )
        }
    }
    fun updatePasswordConfirmationFieldState(entry: String) {
        _uiState.update { currentState ->
            currentState.copy(
                passwordConfirmation = entry
            )
        }
    }
    /*fun clearPasswordFieldState() {
        uiState.value.password = ""
    }*/
    fun clearAllFieldStates() {
        _uiState.update { currentState ->
            currentState.copy(
                email = "" ,
                password = "",
                passwordConfirmation = ""
            )
        }
    }
    fun updateVisibilityStatus(status: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                isVisible = status
            )
        }
    }

    fun updateErrorStatus(status: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                isError = status
            )
        }
    }
    /*fun updateResultMessageState(entry: String) {
        _uiState.update { currentState ->
            currentState.copy(
                resultMessage = entry
            )
        }
    } // debug*/
}