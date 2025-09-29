package com.dailybox.management.domain.user.usecase

import com.dailybox.management.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class CheckUserSessionUseCase(
    private val userPreferencesRepository: UserPreferencesRepository
) {
    operator fun invoke(): Flow<SessionState> {
        return userPreferencesRepository.authToken.map { token ->
            if (token.isNullOrEmpty()) {
                SessionState.LoggedOut
            } else {
                SessionState.LoggedIn
            }
        }.distinctUntilChanged()
    }
}

sealed class SessionState {
    data object LoggedIn : SessionState()
    data object LoggedOut : SessionState()
    data object LoggedLoading : SessionState()
}