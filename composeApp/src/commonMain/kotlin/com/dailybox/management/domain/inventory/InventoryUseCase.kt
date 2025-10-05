package com.dailybox.management.domain.inventory

import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.data.repository.InventoryRepository
import kotlinx.coroutines.flow.Flow

class InventoryUseCase(
    private val inventoryRepository: InventoryRepository
) {

    fun getProductWithUnits(): Flow<List<ProductWithUnits>> = inventoryRepository.getProductWithUnits()
    suspend fun getProductById(idProduct: Long): ProductWithUnits? =
        inventoryRepository.getProductById(idProduct = idProduct)
}