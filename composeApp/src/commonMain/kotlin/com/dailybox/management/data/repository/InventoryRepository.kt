package com.dailybox.management.data.repository

import androidx.paging.PagingSource
import com.dailybox.management.data.dao.InventoryDao
import com.dailybox.management.data.entities.InventoryMovementEntity
import com.dailybox.management.data.entities.StockEntity
import com.dailybox.management.data.relations.ProductWithStock
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.domain.inventory.model.InventoryMovementUI
import kotlinx.coroutines.flow.Flow
import com.dailybox.management.data.relations.InventoryMovementWithDetails
import kotlinx.datetime.LocalDateTime
class InventoryRepository(
    private val inventoryDao: InventoryDao
) {
    fun getProductWithUnits(): Flow<List<ProductWithUnits>> = inventoryDao.getProductWithUnit()

    suspend fun getProductById(idProduct: Long): ProductWithUnits? =
        inventoryDao.getProductById(idProduct = idProduct)

    suspend fun getStockById(idStock: Long): ProductWithStock? =
        inventoryDao.getStockById(idStock = idStock)


    suspend fun updateStockAndInsertInventoryMovement(
        stockEntity: StockEntity,
        inventoryMovementEntity: InventoryMovementEntity
    ) = inventoryDao.updateStockAndInsertInventoryMovement(
        stockEntity = stockEntity,
        inventoryMovementEntity = inventoryMovementEntity,
    )

    suspend fun insertProductWithStockAndMovement(
        stockEntity: StockEntity,
        movementEntity: InventoryMovementEntity
    ) =
        inventoryDao.insertProductWithStockAndMovement(
            stockEntity = stockEntity,
            movementEntity = movementEntity,
        )


    suspend fun getStocksManualPaged(
        limit: Int,
        offset: Int,
        query: String?
    ): List<ProductWithStock> {
        return inventoryDao.getStocksManualPaged(limit, offset, query)
    }

    fun getStocksPagingSource(query: String?): PagingSource<Int, ProductWithStock> {
        return inventoryDao.getStocksPagingSource(query)
    }

    fun getMovementsPagingSource(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        productId: Long?,
        movementType: String?
    ): PagingSource<Int, InventoryMovementWithDetails> {
        return inventoryDao.getMovementsPagingSource(
            fromDate,
            toDate,
            productId,
            movementType
        )
    }

    suspend fun consolidateStocks(idProduct: Long, idStockToKeep: Long) {
        inventoryDao.deleteStocksForProductExcept(idProduct, idStockToKeep)
    }

    suspend fun getMovementsPaginated(
        limit: Int,
        offset: Int,
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        productId: Long?,
        movementType: String?
    ): List<InventoryMovementUI> {
        return inventoryDao.getMovementsManualPaged(
            limit,
            offset,
            fromDate,
            toDate,
            productId,
            movementType
        ).map { detail ->
            InventoryMovementUI(
                id = detail.movement.id,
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