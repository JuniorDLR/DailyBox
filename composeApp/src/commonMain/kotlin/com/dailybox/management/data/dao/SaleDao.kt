package com.dailybox.management.data.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.dailybox.management.data.entities.DebtorEntity
import com.dailybox.management.data.entities.SalesDetailEntity
import com.dailybox.management.data.entities.SalesEntity
import com.dailybox.management.domain.debt.model.DebtDetailModel
import com.dailybox.management.domain.sale.DailySalesSummary
import com.dailybox.management.domain.sale.ProductReportSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime
import com.dailybox.management.data.relations.DetailWithProduct
import com.dailybox.management.data.relations.SaleWithClient

@Dao
interface SaleDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addSale(salesEntity: SalesEntity): Long

    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun updateSale(salesEntity: SalesEntity)

    @Delete
    suspend fun deleteSale(salesEntity: SalesEntity)

    @Query(value = "DELETE FROM sales WHERE id_sale =:idSale")
    suspend fun deleteSaleById(idSale: Long)

    @Query(
        """
SELECT DISTINCT 
    COALESCE(s.id_debtor, -1) AS id_debtor,
    COALESCE(d.first_name,'') AS first_name,
    COALESCE(d.last_name,'') AS last_name,
    d.last_sale_date
FROM sales s
LEFT JOIN debtor d ON s.id_debtor = d.id_debtor
ORDER BY d.first_name, d.last_name;

"""
    )
    fun getAllDebtorsIncludingCashSales(): Flow<List<DebtorEntity>>


    @Query("SELECT * FROM sales")
    fun getAllSales(): Flow<List<SalesEntity>>

    @Query(
        """
        SELECT * FROM sales
        WHERE (:fromDate IS NULL OR sale_date >= :fromDate)
        AND (:toDate IS NULL OR sale_date <= :toDate)
        ORDER BY sale_date DESC
    """
    )
    fun getSalesByDateRange(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?
    ): Flow<List<SalesEntity>>

    @Query(
        """
        SELECT s.*, d.first_name as clientFirstName, d.last_name as clientLastName 
        FROM sales s
        LEFT JOIN debtor d ON s.id_debtor = d.id_debtor
        WHERE (:fromDate IS NULL OR s.sale_date >= :fromDate)
        AND (:toDate IS NULL OR s.sale_date <= :toDate)
        AND (:isCredit IS NULL OR s.is_credit = :isCredit)
        ORDER BY s.sale_date DESC
        LIMIT :limit OFFSET :offset
    """
    )
    suspend fun getSalesManualPaged(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        isCredit: Boolean?,
        limit: Int,
        offset: Int
    ): List<SaleWithClient>




    @Query(
        """
        SELECT 
            sd.id as detailId,
            s.id_sale as idSale,
            p.name as productName,
            p.measure as productMeasure,
            sd.quantity as quantity, 
            s.sale_date as saleDate, 
            sd.total as total, 
            s.is_paid as isPaid
        FROM sales s
        JOIN sales_detail sd ON s.id_sale = sd.id_sale
        JOIN products p ON sd.id_product = p.id_product
        WHERE s.id_debtor = :debtorId AND s.is_credit = 1
        ORDER BY s.sale_date DESC
    """
    )
    fun getDebtDetails(debtorId: Long): Flow<List<DebtDetailModel>>

    @Query(
        """
        SELECT 
            COALESCE(SUM(total_sale), 0.0) as total, 
            COUNT(*) as count 
        FROM sales 
        WHERE sale_date >= :fromDate AND sale_date <= :toDate
    """
    )
    fun getSalesSummaryByDateRange(fromDate: LocalDateTime, toDate: LocalDateTime): Flow<DailySalesSummary>

    @Query(
        """
        SELECT COUNT(DISTINCT id_debtor) 
        FROM sales 
        WHERE is_paid = 0 AND is_credit = 1 AND id_debtor IS NOT NULL
    """
    )
    fun getDebtorsCountWithPendingPayments(): Flow<Int>



    @Query("UPDATE sales SET is_paid = 1 WHERE id_sale = :saleId")
    suspend fun markSaleAsPaid(saleId: Long)

    @Query("UPDATE sales SET is_paid = 1 WHERE id_debtor = :debtorId AND is_credit = 1 AND is_paid = 0")
    suspend fun markAllDebtsAsPaid(debtorId: Long)

    @Query("SELECT * FROM sales WHERE id_sale = :saleId")
    suspend fun getSaleById(saleId: Long): SalesEntity?

    @Query("SELECT * FROM sales_detail WHERE id = :detailId")
    suspend fun getDetailById(detailId: Long): SalesDetailEntity?

    @Query("SELECT COUNT(*) FROM sales_detail WHERE id_sale = :saleId")
    suspend fun countItemsInSale(saleId: Long): Int

    @Query("SELECT * FROM sales_detail WHERE id_sale = :saleId")
    suspend fun getSalesDetailEntities(saleId: Long): List<SalesDetailEntity>

    @Query("UPDATE sales_detail SET id_sale = :newSaleId WHERE id = :detailId")
    suspend fun updateDetailSaleId(detailId: Long, newSaleId: Long)

    @Query("UPDATE sales SET total_sale = :newTotal WHERE id_sale = :saleId")
    suspend fun updateSaleTotal(saleId: Long, newTotal: Double)

    @Query(
        """
        SELECT 
            s.*, 
            d.first_name as clientFirstName, 
            d.last_name as clientLastName 
        FROM sales s
        LEFT JOIN debtor d ON s.id_debtor = d.id_debtor
        WHERE s.id_sale = :saleId
    """
    )
    fun getSaleWithClientById(saleId: Long): Flow<SaleWithClient?>

    @Query(
        """
        SELECT 
            sd.*, 
            p.name as productName, 
            p.measure as productMeasure, 
            u.unit_type as unitType
        FROM sales_detail sd
        JOIN products p ON sd.id_product = p.id_product
        JOIN units u ON sd.id_unit = u.id_unit
        WHERE sd.id_sale = :saleId
    """
    )
    fun getSaleDetailsWithProduct(saleId: Long): Flow<List<DetailWithProduct>>
    @Query(
        """
        SELECT 
            COALESCE(SUM(quantity), 0) 
        FROM sales_detail sd
        JOIN sales s ON sd.id_sale = s.id_sale
        WHERE s.sale_date >= :fromDate AND s.sale_date <= :toDate
    """
    )
    fun getProductsSoldQuantity(fromDate: LocalDateTime, toDate: LocalDateTime): Flow<Int>

    @Query(
        """
        SELECT 
            p.name as productName,
            p.measure as measure,
            COALESCE(SUM(sd.quantity * CAST(u.quantity_units AS REAL)), 0) as quantitySold,
            COALESCE(SUM(sd.total), 0.0) as totalSales,
            (
                SELECT SUM(st.total_purchase_price) * 1.0 / SUM(st.quantity_unit_per_box) 
                FROM stocks st 
                WHERE st.id_product = p.id_product AND st.quantity_unit_per_box > 0
            ) as averageCost
        FROM sales_detail sd
        JOIN sales s ON sd.id_sale = s.id_sale
        JOIN products p ON sd.id_product = p.id_product
        JOIN units u ON sd.id_unit = u.id_unit
        WHERE s.sale_date >= :fromDate AND s.sale_date <= :toDate
        GROUP BY p.id_product
        ORDER BY totalSales DESC
    """
    )
    fun getProductReportsByDateRange(fromDate: LocalDateTime, toDate: LocalDateTime): Flow<List<ProductReportSummary>>

    @Query(
        """
        SELECT 
            p.name as productName,
            p.measure as measure,
            COALESCE(SUM(sd.quantity * CAST(u.quantity_units AS REAL)), 0) as quantitySold,
            COALESCE(SUM(sd.total), 0.0) as totalSales,
            (
                SELECT SUM(st.total_purchase_price) * 1.0 / SUM(st.quantity_unit_per_box) 
                FROM stocks st 
                WHERE st.id_product = p.id_product AND st.quantity_unit_per_box > 0
            ) as averageCost
        FROM sales_detail sd
        JOIN sales s ON sd.id_sale = s.id_sale
        JOIN products p ON sd.id_product = p.id_product
        JOIN units u ON sd.id_unit = u.id_unit
        WHERE s.sale_date >= :fromDate AND s.sale_date <= :toDate
        GROUP BY p.id_product
        ORDER BY totalSales DESC
    """
    )
    fun getProductReportsPagingSource(fromDate: LocalDateTime, toDate: LocalDateTime): PagingSource<Int, ProductReportSummary>

    @Query(
        """
        SELECT 
            p.name as productName,
            p.measure as measure,
            COALESCE(SUM(sd.quantity * CAST(u.quantity_units AS REAL)), 0) as quantitySold,
            COALESCE(SUM(sd.total), 0.0) as totalSales,
            (
                SELECT SUM(st.total_purchase_price) * 1.0 / SUM(st.quantity_unit_per_box) 
                FROM stocks st 
                WHERE st.id_product = p.id_product AND st.quantity_unit_per_box > 0
            ) as averageCost
        FROM sales_detail sd
        JOIN sales s ON sd.id_sale = s.id_sale
        JOIN products p ON sd.id_product = p.id_product
        JOIN units u ON sd.id_unit = u.id_unit
        WHERE s.sale_date >= :fromDate AND s.sale_date <= :toDate
        GROUP BY p.id_product
        ORDER BY totalSales DESC
        LIMIT :limit OFFSET :offset
    """
    )
    suspend fun getProductReportsManualPaged(
        fromDate: LocalDateTime,
        toDate: LocalDateTime,
        limit: Int,
        offset: Int
    ): List<ProductReportSummary>

    @Query("""
        SELECT 
            p.name as productName,
            p.measure as measure,
            COALESCE(SUM(sd.quantity * CAST(u.quantity_units AS REAL)), 0) as quantitySold,
            COALESCE(SUM(sd.total), 0.0) as totalSales,
            (
                SELECT SUM(st.total_purchase_price) * 1.0 / SUM(st.quantity_unit_per_box) 
                FROM stocks st 
                WHERE st.id_product = p.id_product AND st.quantity_unit_per_box > 0
            ) as averageCost
        FROM sales_detail sd
        JOIN sales s ON sd.id_sale = s.id_sale
        JOIN products p ON sd.id_product = p.id_product
        JOIN units u ON sd.id_unit = u.id_unit
        GROUP BY p.id_product
        ORDER BY totalSales DESC
        LIMIT 10
    """)
    fun getTopSellingProducts(): Flow<List<ProductReportSummary>>


    @Query(
        """
        SELECT s.*, d.first_name as clientFirstName, d.last_name as clientLastName 
        FROM sales s
        LEFT JOIN debtor d ON s.id_debtor = d.id_debtor
        WHERE (:fromDate IS NULL OR s.sale_date >= :fromDate)
        AND (:toDate IS NULL OR s.sale_date <= :toDate)
        AND (:isCredit IS NULL OR s.is_credit = :isCredit)
        ORDER BY s.sale_date DESC
    """
    )
    fun getSalesPagingSource(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        isCredit: Boolean?
    ): PagingSource<Int, SaleWithClient>

    @Query("""
        SELECT 
            sd.id as detailId,
            s.id_sale as idSale,
            p.name as productName,
            p.measure as productMeasure,
            sd.quantity as quantity, 
            s.sale_date as saleDate, 
            sd.total as total, 
            s.is_paid as isPaid
        FROM sales s
        JOIN sales_detail sd ON s.id_sale = sd.id_sale
        JOIN products p ON sd.id_product = p.id_product
        WHERE s.id_debtor = :debtorId AND s.is_credit = 1 AND s.is_paid = 0
        ORDER BY s.sale_date DESC
    """)
    fun getUnpaidCreditSalesPagingSource(
        debtorId: Long
    ): PagingSource<Int, DebtDetailModel>

    @Query("""
        SELECT 
            sd.id as detailId,
            s.id_sale as idSale,
            p.name as productName,
            p.measure as productMeasure,
            sd.quantity as quantity, 
            s.sale_date as saleDate, 
            sd.total as total, 
            s.is_paid as isPaid
        FROM sales s
        JOIN sales_detail sd ON s.id_sale = sd.id_sale
        JOIN products p ON sd.id_product = p.id_product
        WHERE s.id_debtor = :debtorId AND s.is_credit = 1 AND s.is_paid = 1
        ORDER BY s.sale_date DESC
    """)
    fun getPaidCreditSalesPagingSource(
        debtorId: Long
    ): PagingSource<Int, DebtDetailModel>

    @Query("""
        SELECT 
            sd.id as detailId,
            s.id_sale as idSale,
            p.name as productName,
            p.measure as productMeasure,
            sd.quantity as quantity, 
            s.sale_date as saleDate, 
            sd.total as total, 
            s.is_paid as isPaid
        FROM sales s
        JOIN sales_detail sd ON s.id_sale = sd.id_sale
        JOIN products p ON sd.id_product = p.id_product
        WHERE s.id_debtor = :debtorId AND s.is_credit = 1 AND s.is_paid = 0
        ORDER BY s.sale_date DESC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getUnpaidCreditSalesPaged(debtorId: Long, limit: Int, offset: Int): List<DebtDetailModel>

    @Query("""
        SELECT 
            sd.id as detailId,
            s.id_sale as idSale,
            p.name as productName,
            p.measure as productMeasure,
            sd.quantity as quantity, 
            s.sale_date as saleDate, 
            sd.total as total, 
            s.is_paid as isPaid
        FROM sales s
        JOIN sales_detail sd ON s.id_sale = sd.id_sale
        JOIN products p ON sd.id_product = p.id_product
        WHERE s.id_debtor = :debtorId AND s.is_credit = 1 AND s.is_paid = 1
        ORDER BY s.sale_date DESC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getPaidCreditSalesPaged(debtorId: Long, limit: Int, offset: Int): List<DebtDetailModel>
}
