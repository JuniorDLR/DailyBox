package com.dailybox.management.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.dailybox.management.data.entities.DebtorEntity
import com.dailybox.management.data.entities.SalesEntity
import com.dailybox.management.data.relations.DebtorWithSales
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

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

    @Query("SELECT id_product FROM products WHERE name = :name AND measure = :measure LIMIT 1")
    suspend fun getIdProductById(name: String, measure: String): Long?
    @Query("SELECT quantity_unit_per_box FROM stocks WHERE id_product=:idProduct LIMIT 1")
    suspend fun getStockById(idProduct:Long?): Int?

    @Query(
        """
    SELECT * FROM debtor
    WHERE :fullName IS NULL
       OR TRIM(:fullName) = ''
       OR (first_name || ' ' || last_name) LIKE '%' || :fullName || '%'
    ORDER BY first_name ASC
"""
    )
    fun searchDebtorsByFullName(fullName: String?): Flow<List<DebtorEntity>>

    @Query("""
    SELECT id_debtor 
    FROM debtor 
    WHERE LOWER(first_name) LIKE '%' || LOWER(:firstName) || '%' 
      AND LOWER(last_name) LIKE '%' || LOWER(:lastName) || '%' 
    LIMIT 1
""")
    suspend fun getIdByFullName(firstName: String, lastName: String): Long?


    @Transaction
    @Query("SELECT * FROM debtor")
    fun getDebtorsWithSales(): Flow<List<DebtorWithSales>>

    @Query("""
SELECT DISTINCT 
    COALESCE(s.id_debtor, -1) AS id_debtor,
    COALESCE(d.first_name,'') AS first_name,
    COALESCE(d.last_name,'') AS last_name
FROM sales s
LEFT JOIN debtor d ON s.id_debtor = d.id_debtor
ORDER BY d.first_name, d.last_name;

""")
    fun getAllDebtorsIncludingCashSales(): Flow<List<DebtorEntity>>

    

    @Query("SELECT * FROM sales")
    fun getAllSales(): Flow<List<SalesEntity>>

    @Query("""
        SELECT * FROM sales
        WHERE (:fromDate IS NULL OR sale_date >= :fromDate)
        AND (:toDate IS NULL OR sale_date <= :toDate)
        ORDER BY sale_date DESC
    """)
    fun getSalesByDateRange(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?
    ): Flow<List<SalesEntity>>







}