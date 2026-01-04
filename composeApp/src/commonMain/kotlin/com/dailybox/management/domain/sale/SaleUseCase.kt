package com.dailybox.management.domain.sale

import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.dailybox.management.data.entities.DebtorEntity
import com.dailybox.management.data.relations.DetailWithProduct
import com.dailybox.management.data.repository.SalesRepository
import com.dailybox.management.domain.saleDetail.SalesDetailModel
import com.dailybox.management.domain.saleDetail.toEntityList
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime
import com.dailybox.management.data.relations.SaleWithClient
import com.dailybox.management.domain.debt.model.DebtDetailModel

class SaleUseCase(
    private val salesRepository: SalesRepository
) {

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

    suspend fun deleteSaleWithInventoryUpdate(saleId: Long) {
        salesRepository.deleteSaleWithInventoryUpdate(saleId)
    }

    suspend fun getIdProductById(name: String, measure: String): Long? =
        salesRepository.getIdProductById(name = name, measure = measure)

    fun searchDebtorsByFullName(fullName: String?): Flow<List<DebtorEntity>> =
        salesRepository.searchDebtorsByFullName(fullName = fullName)


   suspend fun getStockById(idProduct: Long?): Int? = salesRepository.getStockById(idProduct=idProduct)

    fun getSaleWithClientById(saleId: Long): Flow<SaleWithClient?> =
        salesRepository.getSaleWithClientById(saleId)

    fun getSaleDetailsWithProduct(saleId: Long): Flow<List<DetailWithProduct>> =
        salesRepository.getSaleDetailsWithProduct(saleId)

    fun getDailySalesSummary(date: LocalDateTime): Flow<DailySalesSummary> =
        salesRepository.getDailySalesSummary(date)

    fun getSalesSummary(start: LocalDateTime, end: LocalDateTime): Flow<DailySalesSummary> =
        salesRepository.getSalesSummaryByDateRange(start, end)

    fun getWeeklySalesSummary(startOfWeek: LocalDateTime, endOfWeek: LocalDateTime): Flow<DailySalesSummary> =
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

    suspend fun getUnpaidCreditSalesPaged(
        debtorId: Long,
        limit: Int,
        offset: Int
    ): List<DebtDetailModel> = salesRepository.getUnpaidCreditSalesPaged(debtorId, limit, offset)

    suspend fun getPaidCreditSalesPaged(
        debtorId: Long,
        limit: Int,
        offset: Int
    ): List<DebtDetailModel> = salesRepository.getPaidCreditSalesPaged(debtorId, limit, offset)

    fun getSalesPager(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        isCredit: Boolean?
    ): Pager<Int, SaleWithClient> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false,
                prefetchDistance = 5
            ),
            pagingSourceFactory = {
                salesRepository.getSalesPagingSource(fromDate, toDate, isCredit)
            }
        )
    }

    fun getUnpaidCreditSalesPager(
        debtorId: Long
    ): Pager<Int, DebtDetailModel> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false,
                prefetchDistance = 5
            ),
            pagingSourceFactory = {
                salesRepository.getUnpaidCreditSalesPagingSource(debtorId)
            }
        )
    }

    fun getPaidCreditSalesPager(
        debtorId: Long
    ): Pager<Int, DebtDetailModel> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false,
                prefetchDistance = 5
            ),
            pagingSourceFactory = {
                salesRepository.getPaidCreditSalesPagingSource(debtorId)
            }
        )
    }

    suspend fun getProductReportsManualPaged(
        fromDate: LocalDateTime,
        toDate: LocalDateTime,
        limit: Int,
        offset: Int
    ): List<ProductReportSummary> {
        return salesRepository.getProductReportsManualPaged(fromDate, toDate, limit, offset)
    }

    fun getProductReportsPager(
        fromDate: LocalDateTime,
        toDate: LocalDateTime
    ): Pager<Int, ProductReportSummary> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false,
                prefetchDistance = 5
            ),
            pagingSourceFactory = {
                salesRepository.getProductReportsPagingSource(fromDate, toDate)
            }
        )
    }
}
