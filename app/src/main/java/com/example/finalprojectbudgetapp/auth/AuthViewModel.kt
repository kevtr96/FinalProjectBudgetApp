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

    val titleTextVisible1: Boolean = false,
    val titleTextVisible2: Boolean = false,
    val titleTextVisible3: Boolean = false,
    val mainContentVisible: Boolean = false,

    val isErrorAuth: Boolean = false,
    val isVisibleAuth: Boolean = false,
    val isErrorSignUp: Boolean = false,
    val isVisibleSignUp: Boolean = false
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
        onSuccess: () -> Unit,
        onFail: () -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                //user = auth.currentUser
                onSuccess()
                //updateResultMessageState("Account creation successful.") // debug
            }
            .addOnFailureListener {
                onFail()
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

    fun updateVisibilityTitle1(isVisible: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                titleTextVisible1 = isVisible
            )
        }
    }
    fun updateVisibilityTitle2(isVisible: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                titleTextVisible2 = isVisible
            )
        }
    }
    fun updateVisibilityTitle3(isVisible: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                titleTextVisible3 = isVisible
            )
        }
    }
    fun updateVisibilityMain(isVisible: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                mainContentVisible = isVisible
            )
        }
    }
    fun introAnimation() {
        updateVisibilityTitle1(true)
        updateVisibilityTitle2(true)
        updateVisibilityTitle3(true)
        updateVisibilityMain(true)
    }

    fun updateVisibilityStatusAuth(status: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                isVisibleAuth = status
            )
        }
    }
    fun updateErrorStatusAuth(status: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                isErrorAuth = status
            )
        }
    }
    fun statusIsSuccessAuth() {
        updateVisibilityStatusAuth(true)
        updateErrorStatusAuth(false)
    }
    fun statusResetAuth() {
        updateVisibilityStatusAuth(false)
        updateErrorStatusAuth(false)
    }
    fun statusIsErrorAuth() {
        updateVisibilityStatusAuth(true)
        updateErrorStatusAuth(true)
    }

    fun updateVisibilityStatusSignUp(status: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                isVisibleSignUp = status
            )
        }
    }
    fun updateErrorStatusSignUp(status: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                isErrorSignUp = status
            )
        }
    }

    fun statusIsSuccessSignUp() {
        updateVisibilityStatusSignUp(true)
        updateErrorStatusSignUp(false)
    }
    fun statusResetSignUp() {
        updateVisibilityStatusSignUp(false)
        updateErrorStatusSignUp(false)
    }
    fun statusIsErrorSignUp() {
        updateVisibilityStatusSignUp(true)
        updateErrorStatusSignUp(true)
    }
    /*fun updateResultMessageState(entry: String) {
        _uiState.update { currentState ->
            currentState.copy(
                resultMessage = entry
            )
        }
    } // debug*/
}