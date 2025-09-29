package com.dailybox.management.presentation.authentication.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.domain.user.usecase.AdminUseCase
import com.dailybox.management.domain.user.usecase.SaveSessionUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


class LoginViewModel(
    private val adminUseCase: AdminUseCase,
    private val saveSessionUseCase: SaveSessionUseCase
) : ViewModel() {

    private val _loginUIState = MutableStateFlow(value = LoginUIState())
    val loginUIState: StateFlow<LoginUIState> = _loginUIState


    init {
        viewModelScope.launch {
            if (adminUseCase.getAdmin() != null) {
                _loginUIState.update { it.copy(showRegister = true) }
            }
        }
    }

    fun onUsernameChanged(username: String) {
        _loginUIState.update { it.copy(username = username, usernameError = null) }
    }

    fun onPasswordChanged(password: String) {
        _loginUIState.update { it.copy(password = password, passwordError = null) }
    }

    fun onLoginClicked(onNavigateToHome: () -> Unit) {
        viewModelScope.launch {
            val admin = adminUseCase.getAdmin()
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

            if (admin != null && admin.userName == username && admin.passwordHash == password) {
                saveSessionUseCase.invoke()
                onNavigateToHome()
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
                loginProcessState = loginProcess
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