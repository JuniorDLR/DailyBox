package com.dailybox.management.data.repository

import com.dailybox.management.data.dao.SalesDetailDao
import com.dailybox.management.data.entities.SalesDetailEntity
import com.dailybox.management.data.entities.UnitEntity

class SalesDetailRepository(
    private val salesDetailDao: SalesDetailDao
) {
    suspend fun addSalesDetail(salesDetailEntity: List<SalesDetailEntity>) =
        salesDetailDao.addSalesDetail(
            salesDetailEntity = salesDetailEntity
        )

    suspend fun getUnitsByProduct(idProduct: Long): List<UnitEntity> =
        salesDetailDao.getUnitsByProduct(idProduct)

}