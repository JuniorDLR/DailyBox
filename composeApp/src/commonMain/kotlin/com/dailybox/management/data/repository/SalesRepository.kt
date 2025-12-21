package com.dailybox.management.data.repository

import com.dailybox.management.data.dao.SaleDao
import com.dailybox.management.data.entities.DebtorEntity
import com.dailybox.management.data.entities.SalesEntity
import com.dailybox.management.data.relations.DebtorWithSales
import com.dailybox.management.domain.debt.model.DebtDetailModel
import com.dailybox.management.domain.debt.model.DebtorSummary
import com.dailybox.management.domain.sale.DailySalesSummary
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
        flow = saleDao.getAllDebtorsIncludingCashSales(),
        flow2 = saleDao.getAllSales()
            .map { allSales ->
                allSales.groupBy { it.idDebtor ?: -1L }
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

    fun getDebtDetails(debtorId: Long): Flow<List<DebtDetailModel>> =
        saleDao.getDebtDetails(debtorId = debtorId)

    fun getDailySalesSummary(date: LocalDateTime): Flow<DailySalesSummary> {
        val fromDate = LocalDateTime(date.year, date.month, date.dayOfMonth, 0, 0, 0)
        val toDate = LocalDateTime(date.year, date.month, date.dayOfMonth, 23, 59, 59, 999_999_999)
        return saleDao.getSalesSummaryByDateRange(fromDate = fromDate, toDate = toDate)
    }

    fun getDebtorsCountWithPendingPayments(): Flow<Int> {
        return saleDao.getDebtorsCountWithPendingPayments()
    }

    fun getTopDebtors(): Flow<List<DebtorSummary>> {
        return saleDao.getTopDebtors()
    }
}
