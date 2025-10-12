package com.dailybox.management.domain.inventory

import com.dailybox.management.data.relations.ProductWithStock
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.data.repository.InventoryRepository
import com.dailybox.management.domain.stock.model.StockModel
import com.dailybox.management.domain.stock.model.toDomain
import kotlinx.coroutines.flow.Flow

class InventoryUseCase(
    private val inventoryRepository: InventoryRepository
) {

    fun getProductWithUnits(): Flow<List<ProductWithUnits>> =
        inventoryRepository.getProductWithUnits()

    fun getProductWithStocks(): Flow<List<ProductWithStock>> =
        inventoryRepository.getProductWithStocks()

    suspend fun getProductById(idProduct: Long): ProductWithUnits? =
        inventoryRepository.getProductById(idProduct = idProduct)

    suspend fun getStockById(idStock: Long): ProductWithStock? =
        inventoryRepository.getStockById(idStock = idStock)

    suspend fun updateStockAndInsertInventoryMovement(
        stockEntity: StockModel,
        inventoryMovementEntity: InventoryMovementModel
    ) = inventoryRepository.updateStockAndInsertInventoryMovement(
        stockEntity = stockEntity.toDomain(),
        inventoryMovementEntity = inventoryMovementEntity.toDomain()
    )
}