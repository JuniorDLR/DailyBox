package com.dailybox.management.domain.baseOfDeb


import com.dailybox.management.data.repository.BaseOfDebRepository

class BaseOfDebUseCase(
    private val baseOfDebRepository: BaseOfDebRepository
) {

    suspend fun addBaseOfDebt(baseOfDebModel: BaseOfDebModel) {
        baseOfDebRepository.addBaseOfDebt(
            baseOfDebtEntity = baseOfDebModel.toDomain()
        )
    }
}