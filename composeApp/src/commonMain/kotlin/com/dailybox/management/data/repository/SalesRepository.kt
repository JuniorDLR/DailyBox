package com.dailybox.management.data.repository

import com.dailybox.management.data.dao.SaleDao
import com.dailybox.management.data.entities.DebtorEntity
import com.dailybox.management.data.entities.SalesEntity
import com.dailybox.management.data.relations.DebtorWithSales
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDateTime

class SalesRepository(
    private val saleDao: SaleDao
) {
    suspend fun addSale(salesEntity: SalesEntity): Long = saleDao.addSale(salesEntity = salesEntity)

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

    suspend fun getStockById(idProduct: Long?): Int? = saleDao.getStockById(idProduct = idProduct)

    fun getDebtorsWithSalesAndDebt(): Flow<List<DebtorWithSales>> = combine(
        flow = saleDao.getAllDebtorsIncludingCashSales(), // Query SQL optimizado con DISTINCT y LEFT JOIN
        flow2 = saleDao.getAllSales() // Una sola query para todas las ventas
            .map { allSales ->
                // Agrupar por id_debtor una sola vez en memoria
                // Esto es eficiente porque solo se hace una transformación al final
                allSales.groupBy { it.idDebtor ?: -1L }
            }
    ) { debtors, salesByDebtorId ->
        // Crear el resultado final mapeando cada deudor con sus ventas
        // Usamos map (inmutable) en lugar de mutableListOf para mejor rendimiento
        debtors.map { debtor ->
            val sales = salesByDebtorId[debtor.id] ?: emptyList()
            DebtorWithSales(
                debtor = debtor,
                sales = sales
            )
        }
    }

    fun getDebtorsWithSalesAndDebtByDateRange(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?
    ): Flow<List<DebtorWithSales>> = combine(
        flow = saleDao.getAllDebtorsIncludingCashSales(),
        flow2 = saleDao.getSalesByDateRange(fromDate = fromDate, toDate = toDate)
            .map { filteredSales ->
                filteredSales.groupBy { it.idDebtor ?: -1L }
            }
    ) { debtors, salesByDebtorId ->
        debtors.map { debtor ->
            val sales = salesByDebtorId[debtor.id] ?: emptyList()
            DebtorWithSales(
                debtor = debtor,
                sales = sales
            )
        }
    }
}


