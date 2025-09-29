package com.dailybox.management.domain.user.usecase

import com.dailybox.management.data.repository.UserPreferencesRepository

class LogoutUseCase(
    private val userPreferencesRepository: UserPreferencesRepository
) {


    suspend operator fun invoke() = userPreferencesRepository.clearSession()
}