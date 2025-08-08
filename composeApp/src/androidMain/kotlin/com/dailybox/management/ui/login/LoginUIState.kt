package com.dailybox.management.ui.login



data class LoginUIState(
    val username: String = "",
    val password: String = "",
    val usernameError: String? = null,
    val passwordError: String? = null,
    val isError: Boolean = false,
    val loginProcessState: LoginProcessState = LoginProcessState.Idle
)

sealed class LoginProcessState {
    data object Idle : LoginProcessState()
    data object Loading : LoginProcessState()
}