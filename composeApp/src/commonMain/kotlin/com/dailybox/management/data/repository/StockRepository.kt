package com.dailybox.management.data.repository

import com.dailybox.management.data.dao.StockDao
import com.dailybox.management.data.entities.StockEntity

class StockRepository(
    private val stockDao: StockDao
) {

    suspend fun insertProductWithStock(stockEntity: StockEntity) =
        stockDao.insertProductWithStock(stockEntity)

    suspend fun getIdProductById(name: String, measure: String): Long? =
        stockDao.getIdProductById(name = name, measure = measure)

    suspend fun getTotalStockForProduct(idProduct: Long): Int? =
        stockDao.getTotalStockForProduct(idProduct)
}