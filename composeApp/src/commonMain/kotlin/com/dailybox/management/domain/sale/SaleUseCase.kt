package com.dailybox.management.domain.sale

import com.dailybox.management.data.entities.DebtorEntity
import com.dailybox.management.data.relations.DebtorWithSales
import com.dailybox.management.data.repository.SalesRepository
import com.dailybox.management.domain.saleDetail.SalesDetailModel
import com.dailybox.management.domain.saleDetail.toEntityList
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime
import com.dailybox.management.data.relations.SaleWithClient

class SaleUseCase(
    private val salesRepository: SalesRepository
) {
    suspend fun addSale(saleModel: SaleModel):Long = salesRepository.addSale(
        salesEntity = saleModel.toEntity()
    )

    suspend fun confirmSale(
        saleModel: SaleModel,
        detailModels: List<SalesDetailModel>,
        createBaseDebt: Boolean
    ) {
        salesRepository.confirmSale(
            sale = saleModel.toEntity(),
            details = detailModels.toEntityList(),
            createBaseDebt = createBaseDebt
        )
    }

    suspend fun updateSale(
        saleModel: SaleModel,
        detailModels: List<SalesDetailModel>,
        createBaseDebt: Boolean
    ) {
        salesRepository.updateSale(
            sale = saleModel.toEntity(),
            newDetails = detailModels.toEntityList(),
            createBaseDebt = createBaseDebt
        )
    }

    suspend fun getIdProductById(name: String, measure: String): Long? =
        salesRepository.getIdProductById(name = name, measure = measure)

    fun searchDebtorsByFullName(fullName: String?): Flow<List<DebtorEntity>> =
        salesRepository.searchDebtorsByFullName(fullName = fullName)

    suspend fun getIdByFullName(firstName: String, lastName: String): Long? =
        salesRepository.getIdByFullName(
            firstName = firstName,
            lastName = lastName
        )

   suspend fun getStockById(idProduct: Long?): Int? = salesRepository.getStockById(idProduct=idProduct)
    fun getDebtorsWithSalesAndDebt(): Flow<List<DebtorWithSales>> =salesRepository.getDebtorsWithSalesAndDebt()
    
    fun getDebtorsWithSalesAndDebtByDateRange(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?
    ): Flow<List<DebtorWithSales>> = salesRepository.getDebtorsWithSalesAndDebtByDateRange(
        fromDate = fromDate,
        toDate = toDate
    )

    fun getSaleWithClientById(saleId: Long): Flow<com.dailybox.management.data.relations.SaleWithClient?> =
        salesRepository.getSaleWithClientById(saleId)

    fun getSaleDetailsWithProduct(saleId: Long): Flow<List<com.dailybox.management.data.relations.DetailWithProduct>> =
        salesRepository.getSaleDetailsWithProduct(saleId)

    fun getDailySalesSummary(date: LocalDateTime): Flow<com.dailybox.management.domain.sale.DailySalesSummary> =
        salesRepository.getDailySalesSummary(date)

    fun getWeeklySalesSummary(startOfWeek: LocalDateTime, endOfWeek: LocalDateTime): Flow<com.dailybox.management.domain.sale.DailySalesSummary> =
        salesRepository.getWeeklySalesSummary(startOfWeek, endOfWeek)

    fun getMonthlyProductsSold(startOfMonth: LocalDateTime, endOfMonth: LocalDateTime): Flow<Int> =
        salesRepository.getMonthlyProductsSold(startOfMonth, endOfMonth)

    fun getProductReports(fromDate: LocalDateTime, toDate: LocalDateTime): Flow<List<ProductReportSummary>> =
        salesRepository.getProductReports(fromDate, toDate)

    suspend fun getSalesManualPaged(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        isCredit: Boolean?,
        limit: Int,
        offset: Int
    ): List<SaleWithClient> = salesRepository.getSalesManualPaged(fromDate, toDate, isCredit, limit, offset)
}