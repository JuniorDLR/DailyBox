package com.dailybox.management.domain.saleDetail

import com.dailybox.management.data.entities.UnitEntity
import com.dailybox.management.data.repository.SalesDetailRepository

class SaleDetailUseCase(
    private val salesDetailRepository: SalesDetailRepository
) {

    suspend fun addSalesDetail(salesDetailModel: List<SalesDetailModel>) =
        salesDetailRepository.addSalesDetail(
            salesDetailEntity = salesDetailModel.toEntityList()
        )

    suspend fun getUnitsByProduct(idProduct: Long): List<UnitEntity> =
        salesDetailRepository.getUnitsByProduct(idProduct)

}