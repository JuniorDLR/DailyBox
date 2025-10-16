package com.dailybox.management.data.repository

import com.dailybox.management.data.dao.StockDao


class StockRepository(
    private val stockDao: StockDao
) {



    suspend fun getIdProductById(name: String, measure: String): Long? =
        stockDao.getIdProductById(name = name, measure = measure)

    suspend fun getTotalStockForProduct(idProduct: Long): Int? =
        stockDao.getTotalStockForProduct(idProduct)
}