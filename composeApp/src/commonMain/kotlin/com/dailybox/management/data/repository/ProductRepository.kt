package com.dailybox.management.data.repository

import androidx.paging.PagingSource
import com.dailybox.management.data.dao.ProductDao
import com.dailybox.management.data.entities.ProductEntity
import com.dailybox.management.data.entities.UnitEntity
import com.dailybox.management.domain.stock.model.ProductNameMeasure
import com.dailybox.management.data.relations.ProductWithUnits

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

    suspend fun getProductsManualPaged(
        limit: Int,
        offset: Int,
        query: String?
    ): List<ProductWithUnits> {
        return productDao.getProductsManualPaged(limit, offset, query)
    }

    fun getProductsPagingSource(query: String?): PagingSource<Int, ProductWithUnits> {
        return productDao.getProductsPagingSource(query)
    }

}