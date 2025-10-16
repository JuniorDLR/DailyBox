package com.dailybox.management.domain.stock.usecase

import com.dailybox.management.data.repository.StockRepository

class StockUseCase(
    private val stockRepository: StockRepository
) {

    suspend fun getIdProductById(name: String, measure: String): Long? =
        stockRepository.getIdProductById(name = name, measure = measure)

    suspend fun getTotalStockForProduct(idProduct: Long): Int? =
        stockRepository.getTotalStockForProduct(idProduct)


}