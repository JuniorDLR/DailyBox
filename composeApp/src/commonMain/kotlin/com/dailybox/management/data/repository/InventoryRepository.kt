package com.dailybox.management.data.repository

import com.dailybox.management.data.dao.InventoryDao
import com.dailybox.management.data.entities.InventoryMovementEntity
import com.dailybox.management.data.entities.StockEntity
import com.dailybox.management.data.relations.ProductWithStock
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.domain.inventory.model.InventoryMovementUI
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime
import kotlinx.coroutines.flow.map

class InventoryRepository(
    private val inventoryDao: InventoryDao
) {
    fun getProductWithUnits(): Flow<List<ProductWithUnits>> = inventoryDao.getProductWithUnit()
    fun getProductWithStocks(): Flow<List<ProductWithStock>> = inventoryDao.getProductWithStocks()
    suspend fun getProductById(idProduct: Long): ProductWithUnits? =
        inventoryDao.getProductById(idProduct = idProduct)

    suspend fun getStockById(idStock: Long): ProductWithStock? =
        inventoryDao.getStockById(idStock = idStock)

    suspend fun getStocksByProductId(idProduct: Long): List<StockEntity> =
        inventoryDao.getStocksByProductId(idProduct = idProduct)

    suspend fun updateStockAndInsertInventoryMovement(
        stockEntity: StockEntity,
        inventoryMovementEntity: InventoryMovementEntity
    ) = inventoryDao.updateStockAndInsertInventoryMovement(
        stockEntity = stockEntity,
        inventoryMovementEntity = inventoryMovementEntity
    )

    suspend fun insertProductWithStockAndMovement(
        stockEntity: StockEntity,
        movementEntity: InventoryMovementEntity
    ) =
        inventoryDao.insertProductWithStockAndMovement(
            stockEntity = stockEntity,
            movementEntity = movementEntity
        )
    fun getMovementsByType(type: String?): Flow<List<InventoryMovementUI>> =
        inventoryDao.getMovementsByType(type = type).map { list ->
            list.map { detail ->
                InventoryMovementUI(
                    productName = detail.product.name,
                    productMeasure = detail.product.measure,
                    movementType = detail.movement.movementType,
                    amount = detail.movement.amount,
                    movementDate = detail.movement.movementDate,
                    total = detail.movement.total,
                    description = detail.movement.description,
                    saleId = detail.sale?.id,
                    saleTotal = detail.sale?.totalSale
                )
            }
        }

    fun getFilteredMovements(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        productId: Long?,
        movementType: String?
    ): Flow<List<InventoryMovementUI>> =
        inventoryDao.getFilteredMovements(fromDate, toDate, productId, movementType).map { list ->
            list.map { detail ->
                InventoryMovementUI(
                    productName = detail.product.name,
                    productMeasure = detail.product.measure,
                    movementType = detail.movement.movementType,
                    amount = detail.movement.amount,
                    movementDate = detail.movement.movementDate,
                    total = detail.movement.total,
                    description = detail.movement.description,
                    saleId = detail.sale?.id,
                    saleTotal = detail.sale?.totalSale
                )
            }
        }



}