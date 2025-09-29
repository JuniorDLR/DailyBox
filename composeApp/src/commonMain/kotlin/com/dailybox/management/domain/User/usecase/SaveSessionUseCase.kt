package com.dailybox.management.domain.user.usecase

import com.dailybox.management.data.repository.UserPreferencesRepository
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class SaveSessionUseCase(
    private val userPreferencesRepository: UserPreferencesRepository
) {
    @OptIn(ExperimentalUuidApi::class)
   private fun generateUniqueLocalToken(): String {
        return Uuid.random().toString()
    }

    suspend operator fun invoke() = userPreferencesRepository.saveSession(token = generateUniqueLocalToken())
}