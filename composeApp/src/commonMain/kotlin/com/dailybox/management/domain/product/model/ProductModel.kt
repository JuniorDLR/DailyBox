package com.dailybox.management.domain.product.model

import com.dailybox.management.data.entities.ProductEntity

data class ProductModel(
    val idProduct: Long,
    val name: String,
    val measure: String
)

fun ProductModel.toEntity(): ProductEntity {
    return ProductEntity(
        idProduct = idProduct,
        name = name,
        measure = measure
    )
}


