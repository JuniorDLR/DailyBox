package com.dailybox.management.ui.signup

import com.dailybox.management.ui.login.ProcessState

data class SignUpUIState(
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val usernameError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isError: Boolean = false,
    val signUpProcessState: ProcessState = ProcessState.Idle
)
