package com.dailybox.management.data.repository

import com.dailybox.management.data.dao.ProductDao
import com.dailybox.management.data.entities.ProductEntity
import com.dailybox.management.data.entities.UnitEntity
import com.dailybox.management.data.relations.ProductWithUnits
import kotlinx.coroutines.flow.Flow

class ProductRepository(
    private val productDao: ProductDao
) {

    suspend fun insertProductWithUnits(
        productEntity: ProductEntity,
        units: List<UnitEntity>
    ) {
        productDao.insertProductWithUnits(
            product = productEntity,
            units = units
        )
    }

    fun getProductWithUnits(): Flow<List<ProductWithUnits>> = productDao.getProductWithUnit()

    suspend fun updateProduct(productEntity: ProductEntity) {
        productDao.updateProduct(productEntity = productEntity)
    }

}