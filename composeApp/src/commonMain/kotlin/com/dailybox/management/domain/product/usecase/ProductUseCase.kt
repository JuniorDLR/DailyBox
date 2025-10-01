package com.dailybox.management.domain.product.usecase

import com.dailybox.management.data.entities.ProductEntity
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.data.repository.ProductRepository
import com.dailybox.management.domain.product.model.ProductModel
import com.dailybox.management.domain.product.model.toEntity
import com.dailybox.management.domain.unit.model.UnitModel
import com.dailybox.management.domain.unit.model.toEntity
import kotlinx.coroutines.flow.Flow

class ProductUseCase(
    private val productRepository: ProductRepository
) {
    suspend fun insertProductWithUnits(productModel: ProductModel, unitModel: List<UnitModel>) {
        productRepository.insertProductWithUnits(
            productEntity = productModel.toEntity(),
            units = unitModel.map { it.toEntity() })
    }

    suspend fun updateProduct(productEntity: ProductEntity) {
        productRepository.updateProduct(productEntity = productEntity)
    }

    fun getProductWithUnits(): Flow<List<ProductWithUnits>> = productRepository.getProductWithUnits()

}