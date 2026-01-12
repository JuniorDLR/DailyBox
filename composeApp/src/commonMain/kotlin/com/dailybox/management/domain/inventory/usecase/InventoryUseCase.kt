package com.dailybox.management.domain.inventory.usecase

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.dailybox.management.data.relations.ProductWithStock
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.data.repository.InventoryRepository
import com.dailybox.management.domain.inventory.model.InventoryMovementModel
import com.dailybox.management.domain.inventory.model.InventoryMovementUI
import com.dailybox.management.domain.inventory.model.toEntity
import com.dailybox.management.domain.stock.model.StockModel
import com.dailybox.management.domain.stock.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime
import androidx.paging.map
import kotlinx.coroutines.flow.map
import com.dailybox.management.data.relations.InventoryMovementWithDetails

class InventoryUseCase(
    private val inventoryRepository: InventoryRepository
) {

    fun getProductWithUnits(): Flow<List<ProductWithUnits>> =
        inventoryRepository.getProductWithUnits()

    suspend fun getProductById(idProduct: Long): ProductWithUnits? =
        inventoryRepository.getProductById(idProduct = idProduct)

    suspend fun getStockById(idStock: Long): ProductWithStock? =
        inventoryRepository.getStockById(idStock = idStock)

    suspend fun updateStockAndInsertInventoryMovement(
        stockModel: StockModel,
        inventoryMovementEntity: InventoryMovementModel
    ) = inventoryRepository.updateStockAndInsertInventoryMovement(
        stockEntity = stockModel.toEntity(),
        inventoryMovementEntity = inventoryMovementEntity.toEntity()
    )

    suspend fun insertProductWithStockAndMovement(
        stockModel: StockModel,
        inventoryMovementModel: InventoryMovementModel
    ) =
        inventoryRepository.insertProductWithStockAndMovement(
            stockEntity = stockModel.toEntity(),
            movementEntity = inventoryMovementModel.toEntity()
        )


    suspend fun getStocksManualPaged(
        limit: Int,
        offset: Int,
        query: String?
    ): List<ProductWithStock> {
        return inventoryRepository.getStocksManualPaged(limit, offset, query)
    }

    fun getStocksPager(query: String?): Pager<Int, ProductWithStock> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                prefetchDistance = 5,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { inventoryRepository.getStocksPagingSource(query) }
        )
    }

    fun getMovementsPagingFlow(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        productId: Long?,
        movementType: String?
    ): Flow<PagingData<InventoryMovementUI>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                inventoryRepository.getMovementsPagingSource(
                    fromDate,
                    toDate,
                    productId,
                    movementType
                )
            }
        ).flow.map { pagingData: PagingData<InventoryMovementWithDetails> ->
            pagingData.map { detail: InventoryMovementWithDetails ->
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

    suspend fun getMovementsPaginated(
        limit: Int,
        offset: Int,
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        productId: Long?,
        movementType: String?
    ): List<InventoryMovementUI> {
        return inventoryRepository.getMovementsPaginated(
            limit,
            offset,
            fromDate,
            toDate,
            productId,
            movementType
        )
    }
    suspend fun consolidateStocks(idProduct: Long, idStockToKeep: Long) =
        inventoryRepository.consolidateStocks(idProduct, idStockToKeep)

}