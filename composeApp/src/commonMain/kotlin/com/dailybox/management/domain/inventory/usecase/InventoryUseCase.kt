package com.dailybox.management.domain.inventory.usecase

import com.dailybox.management.data.relations.ProductWithStock
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.data.repository.InventoryRepository
import com.dailybox.management.domain.inventory.model.InventoryMovementModel
import com.dailybox.management.domain.inventory.model.InventoryMovementUI
import com.dailybox.management.domain.inventory.model.toDomain
import com.dailybox.management.domain.stock.model.StockModel
import com.dailybox.management.domain.stock.model.toDomain
import com.dailybox.management.domain.stock.model.toModel
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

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

    suspend fun getStocksByProductId(idProduct: Long): List<StockModel> =
        inventoryRepository.getStocksByProductId(idProduct = idProduct).map { it.toModel() }

    suspend fun updateStockAndInsertInventoryMovement(
        stockModel: StockModel,
        inventoryMovementEntity: InventoryMovementModel
    ) = inventoryRepository.updateStockAndInsertInventoryMovement(
        stockEntity = stockModel.toDomain(),
        inventoryMovementEntity = inventoryMovementEntity.toDomain()
    )

    suspend fun insertProductWithStockAndMovement(
        stockModel: StockModel,
        inventoryMovementModel: InventoryMovementModel
    ) =
        inventoryRepository.insertProductWithStockAndMovement(
            stockEntity = stockModel.toDomain(),
            movementEntity = inventoryMovementModel.toDomain()
        )

    fun getMovementsByType(type: String?): Flow<List<InventoryMovementUI>> =
        inventoryRepository.getMovementsByType(type = type)

    fun getFilteredMovements(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        productId: Long?,
        movementType: String?
    ): Flow<List<InventoryMovementUI>> =
        inventoryRepository.getFilteredMovements(fromDate, toDate, productId, movementType)


}