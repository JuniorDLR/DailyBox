package com.dailybox.management.ui.authentication.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor() : ViewModel() {

    private val _loginUIState = MutableStateFlow(value = LoginUIState())
    val loginUIState: StateFlow<LoginUIState> = _loginUIState


    fun onUsernameChanged(username: String) {
        _loginUIState.update { it.copy(username = username, usernameError = null) }
    }

    fun onPasswordChanged(password: String) {
        _loginUIState.update { it.copy(password = password, passwordError = null) }
    }

    fun onLoginClicked(onNavigateToHome: () -> Unit) {
        viewModelScope.launch {
            val currentState = _loginUIState.value

            val username = currentState.username
            val password = currentState.password

            handleLoading(loginProcess = ProcessState.Loading)
            delay(timeMillis = 2000)

            if (username.isBlank() && password.isBlank()) {
                _loginUIState.update {
                    it.copy(
                        usernameError = "El usuario no puede quedar vacío",
                        passwordError = "La contraseña no puede quedar vacía",
                        loginProcessState = ProcessState.Idle
                    )
                }
                return@launch
            }

            if (username.isBlank()) {
                _loginUIState.update {
                    it.copy(
                        usernameError = "El usuario no puede quedar vacío",
                        loginProcessState = ProcessState.Idle
                    )
                }
                return@launch
            }

            if (password.isBlank()) {
                _loginUIState.update {
                    it.copy(
                        passwordError = "La contraseña no puede quedar vacía",
                        loginProcessState = ProcessState.Idle
                    )
                }
                return@launch
            }

            if (username == "Junaxer" && password == "123") {
                onNavigateToHome()
                handleLoading(loginProcess = ProcessState.Idle)
            } else {

                _loginUIState.update {
                    it.copy(
                        loginProcessState = ProcessState.Idle,
                        isError = true
                    )

                }
            }
        }
    }

    fun handleLoading(loginProcess: ProcessState) {
        _loginUIState.update {
            it.copy(
                usernameError = null,
                passwordError = null,
                loginProcessState = loginProcess,
                username = "",
                password = "",
                isError = false
            )
        }
    }

    fun disableError() {
        _loginUIState.update {
            it.copy(
                isError = false
            )
        }
    }
}