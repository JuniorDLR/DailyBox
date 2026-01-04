package com.dailybox.management.data.repository

import androidx.paging.PagingSource
import com.dailybox.management.data.dao.DebtorDao
import com.dailybox.management.data.dao.ProductDao
import com.dailybox.management.data.dao.SaleDao
import com.dailybox.management.data.dao.StockDao
import com.dailybox.management.data.dao.InventoryDao
import com.dailybox.management.data.dao.SalesDetailDao
import com.dailybox.management.data.dao.BaseOfDebtDao
import com.dailybox.management.data.entities.DebtorEntity
import com.dailybox.management.data.entities.SalesEntity
import com.dailybox.management.data.entities.SalesDetailEntity
import com.dailybox.management.data.entities.BaseOfDebtEntity
import com.dailybox.management.data.entities.InventoryMovementEntity
import com.dailybox.management.data.relations.DetailWithProduct
import com.dailybox.management.domain.debt.model.DebtorSummary
import com.dailybox.management.domain.sale.DailySalesSummary
import com.dailybox.management.domain.sale.ProductReportSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDateTime
import com.dailybox.management.data.relations.SaleWithClient
import com.dailybox.management.domain.debt.model.DebtDetailModel
import com.dailybox.management.domain.inventory.model.MovementConstants
import com.dailybox.management.util.DateUtils

class SalesRepository(
    private val saleDao: SaleDao,
    private val debtorDao: DebtorDao,
    private val productDao: ProductDao,
    private val stockDao: StockDao,
    private val inventoryDao: InventoryDao,
    private val salesDetailDao: SalesDetailDao,
    private val baseOfDebtDao: BaseOfDebtDao
) {
    suspend fun confirmSale(
        sale: SalesEntity,
        details: List<SalesDetailEntity>,
        createBaseDebt: Boolean
    ) {
        val idSale = saleDao.addSale(sale)
        val detailsWithId = details.map { it.copy(idSale = idSale) }
        salesDetailDao.addSalesDetail(detailsWithId)

        processStockUpdate(
            details = detailsWithId,
            saleDate = sale.saleDate,
            saleId = idSale,
            isDeduction = true
        )

        if (createBaseDebt && sale.idDebtor != null) {
            val baseDebts = detailsWithId.map { detail ->
                BaseOfDebtEntity(
                    idDebtor = sale.idDebtor,
                    idProduct = detail.idProduct,
                    amount = detail.quantity,
                    debtDate = sale.saleDate,
                    isPending = true
                )
            }
            baseDebts.forEach { baseOfDebtDao.addBaseOfDebt(it) }
        }

        if (sale.idDebtor != null) {
            debtorDao.updateLastSaleDate(sale.idDebtor, sale.saleDate)
        }
    }

    suspend fun updateSale(
        sale: SalesEntity,
        newDetails: List<SalesDetailEntity>,
        createBaseDebt: Boolean
    ) {
        val oldDetails = saleDao.getSalesDetailEntities(sale.id)

        processStockUpdate(
            details = oldDetails,
            saleDate = sale.saleDate,
            saleId = sale.id,
            isDeduction = false // Restore stock
        )

        saleDao.updateSale(sale)

        salesDetailDao.deleteSalesById(sale.id)

        val detailsWithId = newDetails.map { it.copy(idSale = sale.id) }
        salesDetailDao.addSalesDetail(detailsWithId)

        processStockUpdate(
            details = detailsWithId,
            saleDate = sale.saleDate,
            saleId = sale.id,
            isDeduction = true // Deduct stock
        )
        
        if (createBaseDebt && sale.idDebtor != null) {
             val baseDebts = detailsWithId.map { detail ->
                BaseOfDebtEntity(
                    idDebtor = sale.idDebtor,
                    idProduct = detail.idProduct,
                    amount = detail.quantity,
                    debtDate = sale.saleDate,
                    isPending = true
                )
            }
            baseDebts.forEach { baseOfDebtDao.addBaseOfDebt(it) }
        }
    }

    private suspend fun processStockUpdate(
        details: List<SalesDetailEntity>,
        saleDate: LocalDateTime,
        saleId: Long,
        isDeduction: Boolean
    ) {
        details.forEach { detail ->
            val productWithUnits = inventoryDao.getProductById(detail.idProduct)
            val unit = productWithUnits?.units?.find { it.idUnit == detail.idUnit }
            val conversionFactor = unit?.quantityUnits ?: 1
            val quantityToProcess = detail.quantity * conversionFactor

            val stocks = inventoryDao.getStocksByProductId(detail.idProduct)
            val stockToUpdate = stocks.firstOrNull()

            if (stockToUpdate != null) {
                val currentQuantity = stockToUpdate.quantityUnitPerBox
                val currentTotalPurchasePrice = stockToUpdate.totalPurchasePrice

                val newQuantity = if (isDeduction) {
                    currentQuantity - quantityToProcess
                } else {
                    currentQuantity + quantityToProcess
                }

                val avgCost = if (currentQuantity > 0) currentTotalPurchasePrice / currentQuantity else 0.0
                val newTotalPurchasePrice = newQuantity * avgCost

                val updatedStock = stockToUpdate.copy(
                    quantityUnitPerBox = newQuantity,
                    totalPurchasePrice = newTotalPurchasePrice
                )

                val movementType = if (isDeduction) MovementConstants.MOVEMENT_TYPE_SALE else MovementConstants.MOVEMENT_TYPE_RETURN

                val movementDescription = if (isDeduction) "Venta #$saleId" else "Devolución Venta #$saleId"

                val movement = InventoryMovementEntity(
                    id = 0,
                    idProduct = detail.idProduct,
                    idSale = saleId,
                    movementType = movementType,
                    amount = quantityToProcess,
                    movementDate = saleDate,
                    total = detail.total,
                    description = movementDescription
                )

                inventoryDao.updateStockAndInsertInventoryMovement(
                    stockEntity = updatedStock,
                    inventoryMovementEntity = movement
                )
            }
        }
    }

    suspend fun getIdProductById(name: String, measure: String): Long? =
        productDao.getIdProductById(name = name, measure = measure)

    fun searchDebtorsByFullName(fullName: String?): Flow<List<DebtorEntity>> =
        debtorDao.searchDebtorsByFullName(
            fullName = fullName?.let { "%$it%" }
        )

    suspend fun getStockById(idProduct: Long?): Int? = if(idProduct != null) stockDao.getTotalStockForProduct(idProduct = idProduct) else 0


    fun getDailySalesSummary(date: LocalDateTime): Flow<DailySalesSummary> {
        val fromDate = LocalDateTime(date.year, date.month, date.day, 0, 0, 0)
        val toDate = LocalDateTime(date.year, date.month, date.day, 23, 59, 59, 999_999_999)
        return saleDao.getSalesSummaryByDateRange(fromDate = fromDate, toDate = toDate)
    }

    fun getDebtorsCountWithPendingPayments(): Flow<Int> {
        return saleDao.getDebtorsCountWithPendingPayments()
    }

    suspend fun getUnpaidCreditSalesPaged(
        debtorId: Long,
        limit: Int,
        offset: Int
    ): List<DebtDetailModel> {
        return saleDao.getUnpaidCreditSalesPaged(debtorId, limit, offset)
    }

    suspend fun getPaidCreditSalesPaged(
        debtorId: Long,
        limit: Int,
        offset: Int
    ): List<DebtDetailModel> {
        return saleDao.getPaidCreditSalesPaged(debtorId, limit, offset)
    }

    fun getTopDebtors(): Flow<List<DebtorSummary>> {
        return debtorDao.getTopDebtors()
    }

    suspend fun payDebtDetail(detailId: Long, saleId: Long) {
        val count = saleDao.countItemsInSale(saleId)
        if (count > 1) {
            // Split logic
            val originSale = saleDao.getSaleById(saleId) ?: return
            val detail = saleDao.getDetailById(detailId) ?: return

            // 1. Calculate new totals
            val detailTotal = detail.total
            val newOriginTotal = originSale.totalSale - detailTotal

            // 2. Create new Sale (paid)
            val newSale = originSale.copy(
                id = 0, // AutoGen
                totalSale = detailTotal,
                isPaid = true
            )
            val newSaleId = saleDao.addSale(newSale)

            // 3. Move detail to new Sale
            saleDao.updateDetailSaleId(detailId = detailId, newSaleId = newSaleId)

            // 4. Update origin Sale total
            saleDao.updateSaleTotal(saleId = saleId, newTotal = newOriginTotal)

        } else {
            // Only 1 item, just mark sale as paid
            saleDao.markSaleAsPaid(saleId)
        }
    }

    suspend fun markAllDebtsAsPaid(debtorId: Long) {
        saleDao.markAllDebtsAsPaid(debtorId)
    }

    fun getSaleWithClientById(saleId: Long): Flow<SaleWithClient?> =
        saleDao.getSaleWithClientById(saleId)

    fun getSaleDetailsWithProduct(saleId: Long): Flow<List<DetailWithProduct>> =
        saleDao.getSaleDetailsWithProduct(saleId)

    fun getWeeklySalesSummary(
        startOfWeek: LocalDateTime,
        endOfWeek: LocalDateTime
    ): Flow<DailySalesSummary> {
        return saleDao.getSalesSummaryByDateRange(fromDate = startOfWeek, toDate = endOfWeek)
    }

    fun getSalesSummaryByDateRange(
        fromDate: LocalDateTime,
        toDate: LocalDateTime
    ): Flow<DailySalesSummary> {
        return saleDao.getSalesSummaryByDateRange(fromDate = fromDate, toDate = toDate)
    }

    fun getMonthlyProductsSold(
        startOfMonth: LocalDateTime,
        endOfMonth: LocalDateTime
    ): Flow<Int> {
        return saleDao.getProductsSoldQuantity(fromDate = startOfMonth, toDate = endOfMonth)
    }

    fun getProductReports(
        fromDate: LocalDateTime,
        toDate: LocalDateTime
    ): Flow<List<ProductReportSummary>> {
        return saleDao.getProductReportsByDateRange(fromDate, toDate)
    }

    fun getPendingBaseOfDebts(debtorId: Long): Flow<List<com.dailybox.management.data.models.ContainerDebtDTO>> =
        baseOfDebtDao.getPendingBaseOfDebts(debtorId).map { entities ->
            entities.map { entity ->
                val product = productDao.getProductNameById(entity.idProduct)
                com.dailybox.management.data.models.ContainerDebtDTO(
                    id = entity.id,
                    amount = entity.amount,
                    debtDate = entity.debtDate,
                    productName = product.name,
                    productMeasure = product.measure
                )
            }
        }

    suspend fun returnBaseOfDebt(id: Long) {
        baseOfDebtDao.markAsReturned(id)
    }

    suspend fun deleteSaleWithInventoryUpdate(saleId: Long) {
        val oldDetails = saleDao.getSalesDetailEntities(saleId)
        val sale = saleDao.getSaleById(saleId)

        if (sale != null) {
            oldDetails.forEach { detail ->
                val productWithUnits = inventoryDao.getProductById(detail.idProduct)
                val unit = productWithUnits?.units?.find { it.idUnit == detail.idUnit }
                val conversionFactor = unit?.quantityUnits ?: 1
                val quantityToProcess = detail.quantity * conversionFactor

                val stocks = inventoryDao.getStocksByProductId(detail.idProduct)
                val stockToUpdate = stocks.firstOrNull()

                if (stockToUpdate != null) {
                    val currentQuantity = stockToUpdate.quantityUnitPerBox
                    val newQuantity = currentQuantity + quantityToProcess
                    val currentTotalPurchasePrice = stockToUpdate.totalPurchasePrice
                    val avgCost = if (currentQuantity > 0) currentTotalPurchasePrice / currentQuantity else 0.0
                    val newTotalPurchasePrice = newQuantity * avgCost

                    val updatedStock = stockToUpdate.copy(
                        quantityUnitPerBox = newQuantity,
                        totalPurchasePrice = newTotalPurchasePrice
                    )

                    val movement = InventoryMovementEntity(
                        id = 0,
                        idProduct = detail.idProduct,
                        idSale = saleId,
                        movementType = MovementConstants.MOVEMENT_TYPE_SALE,
                        amount = -quantityToProcess,
                        movementDate = DateUtils.now(),
                        total = detail.total,
                        description = "Venta Eliminada"
                    )

                    inventoryDao.updateStockAndInsertInventoryMovement(
                        stockEntity = updatedStock,
                        inventoryMovementEntity = movement
                    )
                }
            }

            saleDao.deleteSaleById(saleId)
        }
    }

    suspend fun getSalesManualPaged(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        isCredit: Boolean?,
        limit: Int,
        offset: Int
    ): List<SaleWithClient> {
        return saleDao.getSalesManualPaged(fromDate, toDate, isCredit, limit, offset)
    }

    fun getSalesPagingSource(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        isCredit: Boolean?
    ): PagingSource<Int, SaleWithClient> {
        return saleDao.getSalesPagingSource(fromDate, toDate, isCredit)
    }

    fun getUnpaidCreditSalesPagingSource(
        debtorId: Long
    ): PagingSource<Int, DebtDetailModel> {
        return saleDao.getUnpaidCreditSalesPagingSource(debtorId)
    }

    fun getPaidCreditSalesPagingSource(
        debtorId: Long
    ): PagingSource<Int, DebtDetailModel> {
        return saleDao.getPaidCreditSalesPagingSource(debtorId)
    }

    suspend fun getProductReportsManualPaged(
        fromDate: LocalDateTime,
        toDate: LocalDateTime,
        limit: Int,
        offset: Int
    ): List<ProductReportSummary> {
        return saleDao.getProductReportsManualPaged(fromDate, toDate, limit, offset)
    }

    fun getProductReportsPagingSource(
        fromDate: LocalDateTime,
        toDate: LocalDateTime
    ): PagingSource<Int, ProductReportSummary> {
        return saleDao.getProductReportsPagingSource(fromDate, toDate)
    }
}
