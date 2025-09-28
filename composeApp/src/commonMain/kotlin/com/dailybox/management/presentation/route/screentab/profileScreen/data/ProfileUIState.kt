package com.dailybox.management.presentation.route.screentab.profileScreen.data

import com.dailybox.management.presentation.authentication.login.ProcessState

data class ProfileUIState(
    val id: Long = 0,
    val userName: String = "",
    val passwordFields: PasswordFields = PasswordFields(),
    val isPasswordChangeSuccessful: Boolean = false,
    val profileProcessState: ProcessState = ProcessState.Idle
)

data class PasswordFields(
    val currentPassword: String = "",
    val currentError: String? = null,
    val newPassword: String = "",
    val newError: String? = null,
    val confirmPassword: String = "",
    val confirmError: String? = null,
    val passwordFromDB: String = ""
)

