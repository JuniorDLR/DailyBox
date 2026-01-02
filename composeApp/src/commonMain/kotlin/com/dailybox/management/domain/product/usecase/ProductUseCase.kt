package com.dailybox.management.domain.product.usecase

import com.dailybox.management.data.repository.ProductRepository
import com.dailybox.management.domain.product.model.ProductModel
import com.dailybox.management.domain.product.model.toEntity
import com.dailybox.management.domain.stock.model.ProductNameMeasure
import com.dailybox.management.domain.unit.model.UnitModel
import com.dailybox.management.domain.unit.model.toEntity
import com.dailybox.management.data.relations.ProductWithUnits

class ProductUseCase(
    private val productRepository: ProductRepository
) {
    suspend fun insertProductWithUnits(productModel: ProductModel, unitModel: List<UnitModel>) {
        productRepository.insertProductWithUnits(
            productEntity = productModel.toEntity(),
            units = unitModel.map { it.toEntity() })
    }


    suspend fun getProductNameById(idProduct: Long): ProductNameMeasure =
        productRepository.getProductNameById(idProduct = idProduct)

    suspend fun updateProductWithUnits(
        productId: Long,
        productModel: ProductModel,
        units: List<UnitModel>
    ) {
        productRepository.updateProductWithUnits(
            productId = productId,
            productEntity = productModel.toEntity(),
            units = units.map { it.toEntity() }
        )
    }

    suspend fun getProductsManualPaged(
        limit: Int,
        offset: Int,
        query: String?
    ): List<ProductWithUnits> {
        return productRepository.getProductsManualPaged(limit, offset, query)
    }

}