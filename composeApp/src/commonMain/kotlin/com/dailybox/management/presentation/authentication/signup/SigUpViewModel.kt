package com.dailybox.management.presentation.authentication.signup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.domain.user.model.AdminModel
import com.dailybox.management.domain.user.usecase.AdminUseCase
import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.util.PasswordHasher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


class SigUpViewModel(
    val adminUseCase: AdminUseCase
) : ViewModel() {


    private val _signUpUIState = MutableStateFlow(value = SignUpUIState())
    val signUpUIState: StateFlow<SignUpUIState> = _signUpUIState


    fun onUsernameChanged(username: String) {
        _signUpUIState.update { it.copy(username = username, usernameError = null) }
    }

    fun onPasswordChanged(password: String) {
        _signUpUIState.update { it.copy(password = password, passwordError = null) }
    }

    fun onConfirmPasswordChanged(confirmPassword: String) {
        _signUpUIState.update {
            it.copy(
                confirmPassword = confirmPassword,
                confirmPasswordError = null
            )
        }
    }

    fun onSignUpClicked(onNavigateToLogin: () -> Unit) {
        viewModelScope.launch {
            val currentState = _signUpUIState.value

            val username = currentState.username
            val password = currentState.password
            val confirmPassword = currentState.confirmPassword

            _signUpUIState.update {
                it.copy(
                    usernameError = null,
                    passwordError = null,
                    confirmPasswordError = null,
                    signUpProcessState = ProcessState.Loading
                )
            }
            delay(timeMillis = 2000)


            if (username.isBlank() && password.isBlank() && confirmPassword.isBlank()) {
                _signUpUIState.update {
                    it.copy(
                        usernameError = "El usuario no puede quedar vacío",
                        passwordError = "La contraseña no puede quedar vacía",
                        confirmPasswordError = "La confirmación de contraseña no puede quedar vacía",
                        signUpProcessState = ProcessState.Idle
                    )
                }
                return@launch
            }

            if (username.isBlank()) {
                _signUpUIState.update {
                    it.copy(
                        usernameError = "El usuario no puede quedar vacío",
                        signUpProcessState = ProcessState.Idle
                    )
                }
                return@launch
            }

            if (password.isBlank()) {
                _signUpUIState.update {
                    it.copy(
                        passwordError = "La contraseña no puede quedar vacía",
                        signUpProcessState = ProcessState.Idle
                    )
                }
                return@launch
            }

            if (confirmPassword.isBlank()) {
                _signUpUIState.update {
                    it.copy(
                        confirmPasswordError = "La confirmación de contraseña no puede quedar vacía",
                        signUpProcessState = ProcessState.Idle
                    )
                }
                return@launch
            }

            if (confirmPassword != password) {
                _signUpUIState.update {
                    it.copy(
                        confirmPasswordError = "La contraseña no coincide",
                        signUpProcessState = ProcessState.Idle
                    )
                }
                return@launch
            }
            val adminModel = AdminModel(
                userName = username,
                passwordHash = PasswordHasher.hash(confirmPassword)
            )
            adminUseCase.insertUser(adminModel)
            onNavigateToLogin()


        }
    }


}