package com.dailybox.management.data.repository

import com.dailybox.management.data.dao.SaleDao
import com.dailybox.management.data.entities.DebtorEntity
import com.dailybox.management.data.entities.SalesEntity
import kotlinx.coroutines.flow.Flow

class SalesRepository(
    private val saleDao: SaleDao
) {
    suspend fun addSale(salesEntity: SalesEntity):Long = saleDao.addSale(salesEntity = salesEntity)

    suspend fun getIdProductById(name: String, measure: String): Long? =
        saleDao.getIdProductById(name = name, measure = measure)

    fun searchDebtorsByFullName(fullName: String?): Flow<List<DebtorEntity>> =
        saleDao.searchDebtorsByFullName(
            fullName = fullName
        )

    suspend fun getIdByFullName(firstName: String, lastName: String): Long? =
        saleDao.getIdByFullName(
            firstName = firstName,
            lastName = lastName
        )

    suspend fun getStockById(idProduct: Long?): Int?= saleDao.getStockById(idProduct=idProduct)
}


