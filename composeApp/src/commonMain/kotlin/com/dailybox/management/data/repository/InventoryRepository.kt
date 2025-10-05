package com.dailybox.management.data.repository

import com.dailybox.management.data.dao.InventoryDao
import com.dailybox.management.data.relations.ProductWithStock
import com.dailybox.management.data.relations.ProductWithUnits
import kotlinx.coroutines.flow.Flow

class InventoryRepository(
    private val inventoryDao: InventoryDao
) {
    fun getProductWithUnits(): Flow<List<ProductWithUnits>> = inventoryDao.getProductWithUnit()
    fun getProductWithStocks(): Flow<List<ProductWithStock>> = inventoryDao.getProductWithStocks()
    suspend fun getProductById(idProduct: Long): ProductWithUnits? =
        inventoryDao.getProductById(idProduct = idProduct)
}