package com.dailybox.management.data.repository

import com.dailybox.management.data.dao.ProductDao
import com.dailybox.management.data.entities.ProductEntity
import com.dailybox.management.data.entities.UnitEntity
import com.dailybox.management.domain.stock.model.ProductNameMeasure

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

    suspend fun getProductNameById(idProduct: Long): ProductNameMeasure =
        productDao.getProductNameById(idProduct = idProduct)

    suspend fun updateProductWithUnits(
        productId: Long,
        productEntity: ProductEntity,
        units: List<UnitEntity>
    ) {
        productDao.updateProductWithUnits(
            productId = productId,
            productEntity = productEntity,
            units = units
        )
    }

}