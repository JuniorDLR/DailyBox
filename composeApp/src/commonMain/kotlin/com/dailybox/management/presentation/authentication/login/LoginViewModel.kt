package com.dailybox.management.presentation.authentication.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.domain.user.usecase.AdminUseCase
import com.dailybox.management.domain.user.usecase.SaveSessionUseCase
import com.dailybox.management.util.PasswordHasher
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
        checkUserStatus()
    }

    private fun checkUserStatus() {
        viewModelScope.launch {
            if (adminUseCase.getAdmin() != null) {
                _loginUIState.update { it.copy(hasExistingUser = true) }
            } else {
                 _loginUIState.update { it.copy(hasExistingUser = false) }
            }
        }
    }

    fun onUsernameChanged(username: String) {
        _loginUIState.update { it.copy(username = username, usernameError = null) }
    }

    fun onPasswordChanged(password: String) {
        _loginUIState.update { it.copy(password = password, passwordError = null) }
    }

    fun onLoginClicked(onNavigateToHome: () -> Unit, onError: () -> Unit) {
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

            val inputHash = PasswordHasher.hash(password)
            
            if (admin != null) {
                if (admin.passwordHash == inputHash || admin.passwordHash == password) {
                    if (admin.passwordHash == password) {
                         // LEGACY: Plaintext match. Migrate to Hash.
                        val newAdmin = admin.copy(passwordHash = inputHash)
                        adminUseCase.updateAdmin(newAdmin)
                    }
                    saveSessionUseCase.invoke()
                    onNavigateToHome()
                    return@launch
                }
            }
            
            _loginUIState.update {
                it.copy(
                    loginProcessState = ProcessState.Idle,
                    isError = true
                )
            }
            onError()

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

    fun resetState() {
        _loginUIState.update {
            it.copy(
                username = "",
                password = "",
                usernameError = null,
                passwordError = null,
                loginProcessState = ProcessState.Idle,
                isError = false
            )
        }
        checkUserStatus()
    }
}
