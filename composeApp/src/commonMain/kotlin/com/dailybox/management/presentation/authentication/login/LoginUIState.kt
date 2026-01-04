package com.dailybox.management.presentation.authentication.login


data class LoginUIState(
    val username: String = "",
    val password: String = "",
    val usernameError: String? = null,
    val passwordError: String? = null,
    val isError: Boolean = false,
    val hasExistingUser: Boolean = false,
    val loginProcessState: ProcessState = ProcessState.Idle
)

sealed class ProcessState {
    data object Idle : ProcessState()
    data object Loading : ProcessState()
}