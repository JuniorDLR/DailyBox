package com.dailybox.management.data.database


import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import com.dailybox.management.data.dao.AdminDao
import com.dailybox.management.data.dao.BaseOfDebtDao
import com.dailybox.management.data.dao.InventoryDao
import com.dailybox.management.data.dao.product.DebtorDao
import com.dailybox.management.data.dao.product.ExpenseDao
import com.dailybox.management.data.dao.InventoryMovementDao
import com.dailybox.management.data.dao.ProductDao
import com.dailybox.management.data.dao.product.SaleDao
import com.dailybox.management.data.dao.product.SalesDetailDao
import com.dailybox.management.data.dao.product.StockDao
import com.dailybox.management.data.dao.UnitDao
import com.dailybox.management.data.entities.AdminEntity
import com.dailybox.management.data.entities.BaseOfDebtEntity
import com.dailybox.management.data.entities.DebtorEntity
import com.dailybox.management.data.entities.ExpenseEntity
import com.dailybox.management.data.entities.InventoryMovementEntity
import com.dailybox.management.data.entities.ProductEntity
import com.dailybox.management.data.entities.SalesDetailEntity
import com.dailybox.management.data.entities.SalesEntity
import com.dailybox.management.data.entities.StockEntity
import com.dailybox.management.data.entities.UnitEntity
import com.dailybox.management.util.Converters

@Database(
    entities = [
        AdminEntity::class,
        BaseOfDebtEntity::class,
        DebtorEntity::class,
        ExpenseEntity::class,
        InventoryMovementEntity::class,
        ProductEntity::class,
        SalesEntity::class,
        SalesDetailEntity::class,
        StockEntity::class,
        UnitEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class DailyBoxDatabase : RoomDatabase() {

    abstract fun admin(): AdminDao
    abstract fun baseOfDebt(): BaseOfDebtDao
    abstract fun debtorDao(): DebtorDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun inventoryMovementDao(): InventoryMovementDao
    abstract fun productDao(): ProductDao
    abstract fun saleDao(): SaleDao
    abstract fun salesDetailDao(): SalesDetailDao
    abstract fun stockDao(): StockDao
    abstract fun unitDao(): UnitDao

    abstract fun inventoryDao(): InventoryDao

    companion object {
        const val DB_NAME = "dailybox_database.db"
    }

}

@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<DailyBoxDatabase> {
    override fun initialize(): DailyBoxDatabase
}
