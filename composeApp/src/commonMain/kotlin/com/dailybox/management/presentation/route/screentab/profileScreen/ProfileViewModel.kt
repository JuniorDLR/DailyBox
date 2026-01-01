package com.dailybox.management.presentation.route.screentab.profileScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.domain.user.model.AdminModel
import com.dailybox.management.domain.user.usecase.AdminUseCase
import com.dailybox.management.domain.user.usecase.LogoutUseCase
import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.presentation.route.screentab.profileScreen.data.ProfileUIState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.dailybox.management.util.PasswordHasher


class ProfileViewModel(
    val adminUseCase: AdminUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private val _profileUIState = MutableStateFlow(value = ProfileUIState())
    val profileUIState: StateFlow<ProfileUIState> = _profileUIState


    init {
        viewModelScope.launch {
            adminUseCase.getAdmin()?.let { adminModel ->
                _profileUIState.update { profileUIState ->
                    profileUIState.copy(
                        id = adminModel.id,
                        userName = adminModel.userName,
                        passwordFields = profileUIState.passwordFields.copy(
                            passwordFromDB = adminModel.passwordHash
                        )
                    )
                }
            }
        }
    }

    fun onCurrentPassword(currentPassword: String) {
        _profileUIState.update { profileUIState ->
            profileUIState.copy(
                passwordFields = profileUIState.passwordFields.copy(
                    currentError = null, currentPassword = currentPassword
                )
            )
        }
    }

    fun onNewPassword(newPassword: String) {
        _profileUIState.update { profileUIState ->
            profileUIState.copy(
                passwordFields = profileUIState.passwordFields.copy(
                    newPassword = newPassword, newError = null
                )
            )
        }
    }

    fun onConfirmPasswordChanged(confirmPassword: String) {
        _profileUIState.update { profileUIState ->
            profileUIState.copy(
                passwordFields = profileUIState.passwordFields.copy(
                    confirmPassword = confirmPassword, confirmError = null
                )
            )
        }
    }

    fun onChangePassword() {
        viewModelScope.launch {
            val currentState = _profileUIState.value

            val id = currentState.id
            val userName = currentState.userName
            val currentPassword = currentState.passwordFields.currentPassword
            val newPassword = currentState.passwordFields.newPassword
            val confirmPassword = currentState.passwordFields.confirmPassword
            val passwordFromDB = currentState.passwordFields.passwordFromDB

            handleLoading(profileProcessState = ProcessState.Loading)
            delay(timeMillis = 1000)

            // Variables para errores
            var currentError: String? = null
            var newError: String? = null
            var confirmError: String? = null

            // Validaciones
            if (currentPassword.isBlank()) currentError = "Debes ingresar la contraseña actual"
            if (newPassword.isBlank()) newError = "La nueva contraseña no puede quedar vacía"
            if (confirmPassword.isBlank()) confirmError =
                "La confirmación de contraseña no puede quedar vacía"
            if (confirmPassword.isNotBlank() && newPassword.isNotBlank() && confirmPassword != newPassword) {
                confirmError = "La contraseña no coincide"
            }
            if (currentPassword.isNotBlank() && PasswordHasher.hash(currentPassword) != passwordFromDB) {
                currentError = "La contraseña no coincide con la anterior"
            }


            if (currentError != null || newError != null || confirmError != null) {
                _profileUIState.update { profileUIState ->
                    profileUIState.copy(
                        passwordFields = profileUIState.passwordFields.copy(
                            currentError = currentError,
                            newError = newError,
                            confirmError = confirmError
                        ),
                        profileProcessState = ProcessState.Idle
                    )
                }
                return@launch
            }


            val adminModel = AdminModel(id = id, userName = userName, passwordHash = PasswordHasher.hash(confirmPassword))
            adminUseCase.updateAdmin(adminModel = adminModel)
            cleanField()
        }
    }


    fun cleanField() {
        _profileUIState.update { profileUIState ->
            profileUIState.copy(
                passwordFields = profileUIState.passwordFields.copy(
                    currentPassword = "",
                    currentError = null,
                    newPassword = "",
                    newError = null,
                    confirmPassword = "",
                    confirmError = null,
                ),
                profileProcessState = ProcessState.Idle,
                isPasswordChangeSuccessful = true
            )
        }
    }

    fun handleLoading(profileProcessState: ProcessState) {
        _profileUIState.update { profileUIState ->
            profileUIState.copy(
                passwordFields = profileUIState.passwordFields.copy(
                    currentError = null,
                    newError = null,
                    confirmError = null,
                ),
                profileProcessState = profileProcessState
            )
        }
    }

    fun disableToast() {
        _profileUIState.update { profileUIState ->
            profileUIState.copy(
                isPasswordChangeSuccessful = false
            )
        }
    }

    fun onLogoutClicked() {
        viewModelScope.launch {
            logoutUseCase.invoke()
        }
    }


}