package com.dailybox.management.domain.stock


import com.dailybox.management.data.repository.StockRepository
import com.dailybox.management.domain.stock.model.StockModel
import com.dailybox.management.domain.stock.model.toDomain

class StockUseCase(
    private val stockRepository: StockRepository
) {
    suspend fun insertProductWithStock(stockModel: StockModel) {
        stockRepository.insertProductWithStock(stockEntity = stockModel.toDomain())
    }

    suspend fun getIdProductById(name: String, measure: String): Long? =
        stockRepository.getIdProductById(name = name, measure = measure)

    suspend fun getTotalStockForProduct(idProduct: Long): Int? =
        stockRepository.getTotalStockForProduct(idProduct)

}